package com.um.carpoolgreen.safety;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Transaction;

import java.util.Map;

/**
 * Firestore repository for M4 (FR4.1: Post-ride two-way star ratings)
 */
public class RatingRepository {

    private final FirebaseFirestore db;

    // Simple callback interface for UI dialogs/activities to receive success or error
    public interface RatingCallback {
        void onSuccess();
        void onFailure(String errorMessage);
    }

    public RatingRepository() {
        this.db = FirebaseFirestore.getInstance();
    }

    /**
     * Submits a rating and updates the recipient's ratingSum & ratingCount in one transaction.
     */
    public void submitRating(Rating rating, RatingCallback callback) {
        // 1. Validate rating fields on client side first
        if (rating == null || !rating.isValid()) {
            if (callback != null) {
                callback.onFailure("Invalid rating input. Please select 1-5 stars and keep comment under 300 characters.");
            }
            return;
        }

        // 2. Build document references matching DATABASE_SCHEMA.md
        String ratingDocId = Rating.buildRatingId(rating.getBookingId(), rating.getFromUid());
        DocumentReference bookingRef = db.collection("bookings").document(rating.getBookingId());
        DocumentReference ratingRef = db.collection("ratings").document(ratingDocId);
        DocumentReference targetUserRef = db.collection("users").document(rating.getToUid());

        // 3. Run atomic Firestore transaction
        db.runTransaction((Transaction.Function<Void>) transaction -> {
            // Step A: Verify the booking exists and status is "completed"
            DocumentSnapshot bookingSnap = transaction.get(bookingRef);
            if (!bookingSnap.exists()) {
                throw new IllegalStateException("Booking record not found.");
            }
            String status = bookingSnap.getString("status");
            if (!"completed".equalsIgnoreCase(status)) {
                throw new IllegalStateException("You can only rate a completed trip.");
            }

            // Step B: Check that this user has NOT already rated this booking
            DocumentSnapshot existingRatingSnap = transaction.get(ratingRef);
            if (existingRatingSnap.exists()) {
                throw new IllegalStateException("You have already rated this ride.");
            }

            // Step C: Read recipient's current ratingSum and ratingCount
            DocumentSnapshot targetUserSnap = transaction.get(targetUserRef);
            if (!targetUserSnap.exists()) {
                throw new IllegalStateException("Recipient user profile not found.");
            }

            long currentSum = 0L;
            if (targetUserSnap.getLong("ratingSum") != null) {
                currentSum = targetUserSnap.getLong("ratingSum");
            }

            long currentCount = 0L;
            if (targetUserSnap.getLong("ratingCount") != null) {
                currentCount = targetUserSnap.getLong("ratingCount");
            }

            // Step D: Prepare rating payload with server timestamp
            Map<String, Object> ratingData = rating.toMap();
            ratingData.put("createdAt", FieldValue.serverTimestamp());

            // Step E: Write new rating document & atomically increment recipient's totals
            transaction.set(ratingRef, ratingData);
            transaction.update(targetUserRef,
                    "ratingSum", currentSum + rating.getStars(),
                    "ratingCount", currentCount + 1);

            return null;
        }).addOnSuccessListener(unused -> {
            if (callback != null) {
                callback.onSuccess();
            }
        }).addOnFailureListener(e -> {
            if (callback != null) {
                callback.onFailure(e.getMessage() != null ? e.getMessage() : "Failed to submit rating.");
            }
        });
    }
}