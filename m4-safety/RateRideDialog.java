package com.um.carpoolgreen.safety;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import com.um.carpoolgreen.R;

/**
 * UI controller for dialog_rate_ride.xml (FR4.1).
 */
public class RateRideDialog {

    public static void show(Context context,
                            String bookingId,
                            String fromUid,
                            String toUid,
                            String targetUserName,
                            Runnable onRatedSuccess) {
        if (context == null) {
            return;
        }

        // 1. Inflate custom XML layout into an AlertDialog
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_rate_ride, null);
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(dialogView)
                .setCancelable(true)
                .create();

        // 2. Bind XML views using findViewById
        TextView tvTargetName = dialogView.findViewById(R.id.tvRateTargetName);
        RatingBar ratingBar = dialogView.findViewById(R.id.ratingBarStars);
        EditText etComment = dialogView.findViewById(R.id.etRateComment);
        Button btnCancel = dialogView.findViewById(R.id.btnCancelRating);
        Button btnSubmit = dialogView.findViewById(R.id.btnSubmitRating);

        if (targetUserName != null && !targetUserName.isEmpty()) {
            tvTargetName.setText("How was your trip with " + targetUserName + "?");
        }

        // 3. Handle Cancel click
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        // 4. Handle Submit click
        RatingRepository repository = new RatingRepository();
        btnSubmit.setOnClickListener(v -> {
            int stars = (int) ratingBar.getRating();
            if (stars < Rating.MIN_STARS || stars > Rating.MAX_STARS) {
                Toast.makeText(context, "Please select at least 1 star.", Toast.LENGTH_SHORT).show();
                return;
            }

            String comment = etComment.getText().toString().trim();
            Rating newRating = new Rating(bookingId, fromUid, toUid, stars, comment);

            // Disable button to prevent double submission while saving to Firestore
            btnSubmit.setEnabled(false);
            btnSubmit.setText("Saving...");

            repository.submitRating(newRating, new RatingRepository.RatingCallback() {
                @Override
                public void onSuccess() {
                    Toast.makeText(context, "Thank you! Rating submitted.", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    if (onRatedSuccess != null) {
                        onRatedSuccess.run();
                    }
                }

                @Override
                public void onFailure(String errorMessage) {
                    btnSubmit.setEnabled(true);
                    btnSubmit.setText("Submit");
                    Toast.makeText(context, "Error: " + errorMessage, Toast.LENGTH_LONG).show();
                }
            });
        });

        dialog.show();
    }
}