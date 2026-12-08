package com.example.carpoolgreenai;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.carpoolgreenai.ai.DriverMatcher;
import com.example.carpoolgreenai.ai.Pattern;
import com.example.carpoolgreenai.ai.PatternLearner;
import com.example.carpoolgreenai.data.model.DriverTrip;
import com.example.carpoolgreenai.data.model.SearchLog;
import com.example.carpoolgreenai.data.model.Suggestion;
import com.example.carpoolgreenai.util.CsvLoader;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String[] DAY_NAMES = {"", "Mon", "Tue", "Wed", "Thu"};

    private List<SearchLog> logs = new ArrayList<>();
    private List<DriverTrip> trips = new ArrayList<>();
    private final PatternLearner learner = new PatternLearner();
    private final DriverMatcher matcher = new DriverMatcher();
    private LinearLayout suggestionList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left + 32, systemBars.top + 32, systemBars.right + 32, systemBars.bottom + 32);
            return insets;
        });

        suggestionList = findViewById(R.id.suggestionList);

        // 1. Load the seed data from app/src/main/assets (later: Firebase).
        try {
            logs = CsvLoader.loadSearchLogs(new InputStreamReader(
                    getAssets().open("passenger_history.csv"), StandardCharsets.UTF_8));
            trips = CsvLoader.loadDriverTrips(new InputStreamReader(
                    getAssets().open("drivers_trips.csv"), StandardCharsets.UTF_8));
        } catch (IOException e) {
            Toast.makeText(this, "Could not load seed data: " + e.getMessage(), Toast.LENGTH_LONG).show();
            return;
        }

        // 2. Demo only: a dropdown of the 21 seed passengers (later: the logged-in user).
        List<String> passengers = new ArrayList<>();
        for (int i = 1; i <= 21; i++) passengers.add(String.format("P%02d", i));
        Spinner spinner = findViewById(R.id.passengerSpinner);
        spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, passengers));
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                showSuggestions(passengers.get(position));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    // 3. Run the AI for one passenger and show one card per suggestion.
    private void showSuggestions(String passengerUid) {
        suggestionList.removeAllViews();

        List<Pattern> patterns = learner.learn(passengerUid, logs);
        List<Suggestion> suggestions = matcher.match(passengerUid, patterns, trips);

        if (suggestions.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No regular carpool partner yet. Keep searching or booking rides and we'll learn your routine.");
            suggestionList.addView(empty);
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        for (Suggestion s : suggestions) {
            View card = inflater.inflate(R.layout.item_suggestion, suggestionList, false);

            ((TextView) card.findViewById(R.id.driverName))
                    .setText(s.getDriverName() + "  ★ " + s.getDriverRating());
            ((TextView) card.findViewById(R.id.matchSummary))
                    .setText("Matches " + s.getMatchedDays().size() + " days: " + daysText(s));
            ((TextView) card.findViewById(R.id.explanation)).setText(s.getExplanation());

            // FR6.3: accept → create a recurring carpool (demo: confirmation only, no backend yet).
            Button accept = card.findViewById(R.id.acceptButton);
            accept.setOnClickListener(v -> {
                accept.setEnabled(false);
                accept.setText("Requested");
                Toast.makeText(this, "Recurring carpool requested with " + s.getDriverName()
                        + " on " + daysText(s), Toast.LENGTH_SHORT).show();
            });

            suggestionList.addView(card);
        }
    }

    private String daysText(Suggestion s) {
        List<String> names = new ArrayList<>();
        for (int d : s.getMatchedDays()) names.add(DAY_NAMES[d]);
        return String.join(", ", names);
    }
}