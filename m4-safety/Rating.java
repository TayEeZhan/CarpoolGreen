package com.um.carpoolgreen.safety;

import java.util.HashMap;
import java.util.Map;

/**
 * Module: M4 (Safety & Ratings - FR4.1)
 */
public class Rating {

    public static final int MIN_STARS = 1;
    public static final int MAX_STARS = 5;
    public static final int MAX_COMMENT_LENGTH = 300;

    private String ratingId;
    private String bookingId;
    private String fromUid;
    private String toUid;
    private int stars;
    private String comment;

    // 1. Empty constructor required by Firebase Firestore deserialization
    public Rating() {
    }

    // 2. Parameterized constructor to create a new rating object
    public Rating(String bookingId, String fromUid, String toUid, int stars, String comment) {
        this.bookingId = bookingId;
        this.fromUid = fromUid;
        this.toUid = toUid;
        this.stars = stars;
        this.comment = (comment != null) ? comment.trim() : "";
        this.ratingId = buildRatingId(bookingId, fromUid);
    }

    // 3. Helper to build the composite document ID (prevents duplicate ratings per trip)
    public static String buildRatingId(String bookingId, String fromUid) {
        return bookingId + "_" + fromUid;
    }

    // 4. Input validation matching Firestore security rules
    public boolean isValid() {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            return false;
        }
        if (fromUid == null || fromUid.trim().isEmpty()) {
            return false;
        }
        if (toUid == null || toUid.trim().isEmpty() || fromUid.equals(toUid)) {
            return false;
        }
        if (stars < MIN_STARS || stars > MAX_STARS) {
            return false;
        }
        if (comment != null && comment.length() > MAX_COMMENT_LENGTH) {
            return false;
        }
        return true;
    }

    // 5. Convert Rating object into a Map ready for Firestore upload
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("bookingId", bookingId);
        map.put("fromUid", fromUid);
        map.put("toUid", toUid);
        map.put("stars", stars);
        map.put("comment", comment != null ? comment : "");
        return map;
    }

    // 6. Standard Getters and Setters
    public String getRatingId() {
        return ratingId;
    }

    public void setRatingId(String ratingId) {
        this.ratingId = ratingId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getFromUid() {
        return fromUid;
    }

    public void setFromUid(String fromUid) {
        this.fromUid = fromUid;
    }

    public String getToUid() {
        return toUid;
    }

    public void setToUid(String toUid) {
        this.toUid = toUid;
    }

    public int getStars() {
        return stars;
    }

    public void setStars(int stars) {
        this.stars = stars;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}