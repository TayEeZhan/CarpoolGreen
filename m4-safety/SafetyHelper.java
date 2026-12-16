package com.um.carpoolgreen.safety;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

/**
 * Android Intent helper class for M4 (Safety & Ratings).
 * Handles:
 * - FR4.3: One-tap trip details sharing via Android Sharesheet
 * - FR4.4: Emergency SOS confirmation dialog & phone dialer launch
 */
public class SafetyHelper {

    /**
     * FR4.3: Opens Android's native share chooser
     */
    public static void shareTripDetails(Context context,
                                        String driverName,
                                        String plateMasked,
                                        String carModel,
                                        String carColour,
                                        String originZone,
                                        String destZone,
                                        String date,
                                        String departTimeFormatted) {
        if (context == null) {
            return;
        }

        // Reuse the pure-Java formatter from SafetyValidator.java
        String shareMessage = SafetyValidator.buildShareTripMessage(
                driverName,
                plateMasked,
                carModel,
                carColour,
                originZone,
                destZone,
                date,
                departTimeFormatted
        );

        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("text/plain");
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, "CarpoolGreen Trip Safety Details");
        sendIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);

        Intent chooser = Intent.createChooser(sendIntent, "Share Trip Details via");
        context.startActivity(chooser);
    }

    /**
     * FR4.4: Shows a confirmation dialog before launching the phone dialer
     * with Universiti Malaya Security Office's emergency number.
     */
    public static void showSosConfirmationDialog(Context context) {
        if (context == null) {
            return;
        }

        new AlertDialog.Builder(context)
                .setTitle("Emergency SOS")
                .setMessage("Do you want to call Universiti Malaya Security Office ("
                        + SafetyValidator.UM_SECURITY_PHONE + ") now?")
                .setPositiveButton("Call UM Security", (dialog, which) -> openEmergencyDialer(context))
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Helper method that launches Android's dialer using Intent.ACTION_DIAL.
     */
    public static void openEmergencyDialer(Context context) {
        if (context == null) {
            return;
        }

        try {
            Uri phoneUri = Uri.parse("tel:" + SafetyValidator.UM_SECURITY_PHONE);
            Intent dialIntent = new Intent(Intent.ACTION_DIAL, phoneUri);
            context.startActivity(dialIntent);
        } catch (Exception e) {
            Toast.makeText(context, "Unable to open phone dialer.", Toast.LENGTH_SHORT).show();
        }
    }
}