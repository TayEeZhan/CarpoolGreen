package com.carpoolgreen.util;

import com.carpoolgreen.data.model.Trip;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link TripValidator}.
 */
public class TripValidatorTest {

    private static final String TODAY = "2026-12-08";
    private static final int NOW_MIN = 600; // 10:00
    private static final String CAMPUS = "UM";

    private Trip validTrip() {
        Trip trip = new Trip();
        trip.setOriginZoneId("TAMAN");
        trip.setDestZoneId(CAMPUS);
        trip.setDate("2026-12-09");
        trip.setDepartMin(460);
        trip.setSeatsTotal(3);
        trip.setRepeatDays(Arrays.asList(1, 3));
        return trip;
    }

    private Set<String> campusZones() {
        return new HashSet<>(Collections.singletonList(CAMPUS));
    }

    private List<String> validate(Trip trip) {
        return TripValidator.validate(trip, campusZones(), TODAY, NOW_MIN);
    }

    @Test
    public void validTripToCampusHasNoErrors() {
        assertTrue(validate(validTrip()).isEmpty());
    }

    @Test
    public void validReturnTripFromCampusHasNoErrors() {
        Trip trip = validTrip();
        trip.setOriginZoneId(CAMPUS);
        trip.setDestZoneId("TAMAN");
        assertTrue(validate(trip).isEmpty());
    }

    @Test
    public void missingOriginIsRejected() {
        Trip trip = validTrip();
        trip.setOriginZoneId(null);
        assertEquals(1, validate(trip).size());
    }

    @Test
    public void blankDestinationIsRejected() {
        Trip trip = validTrip();
        trip.setDestZoneId("   ");
        assertEquals(1, validate(trip).size());
    }

    @Test
    public void sameOriginAndDestinationIsRejected() {
        Trip trip = validTrip();
        trip.setDestZoneId("TAMAN");
        assertEquals(1, validate(trip).size());
    }

    @Test
    public void bothZonesOnCampusIsRejected() {
        Trip trip = validTrip();
        trip.setOriginZoneId("UM");
        trip.setDestZoneId("FAC");
        Set<String> zones = new HashSet<>(Arrays.asList("UM", "FAC"));
        List<String> errors = TripValidator.validate(trip, zones, TODAY, NOW_MIN);
        assertEquals(1, errors.size());
    }

    @Test
    public void neitherZoneOnCampusIsRejected() {
        Trip trip = validTrip();
        trip.setOriginZoneId("TAMAN");
        trip.setDestZoneId("BUKIT");
        assertEquals(1, validate(trip).size());
    }

    @Test
    public void malformedDateIsRejected() {
        Trip trip = validTrip();
        trip.setDate("2026-1-09");
        assertEquals(1, validate(trip).size());
    }

    @Test
    public void impossibleCalendarDateIsRejected() {
        Trip trip = validTrip();
        trip.setDate("2026-02-30");
        assertEquals(1, validate(trip).size());
    }

    @Test
    public void dateBeforeTodayIsRejected() {
        Trip trip = validTrip();
        trip.setDate("2026-12-07");
        assertEquals(1, validate(trip).size());
    }

    @Test
    public void todayWithLaterDepartureIsValid() {
        Trip trip = validTrip();
        trip.setDate(TODAY);
        trip.setDepartMin(NOW_MIN + 1);
        assertTrue(validate(trip).isEmpty());
    }

    @Test
    public void todayWithDepartureAtCurrentMinuteIsRejected() {
        Trip trip = validTrip();
        trip.setDate(TODAY);
        trip.setDepartMin(NOW_MIN);
        assertEquals(1, validate(trip).size());
    }

    @Test
    public void todayWithDepartureBeforeCurrentMinuteIsRejected() {
        Trip trip = validTrip();
        trip.setDate(TODAY);
        trip.setDepartMin(NOW_MIN - 1);
        assertEquals(1, validate(trip).size());
    }

    @Test
    public void departureBeforeMidnightIsRejected() {
        Trip trip = validTrip();
        trip.setDepartMin(-1);
        assertEquals(1, validate(trip).size());
    }

    @Test
    public void departureAfterLastMinuteOfDayIsRejected() {
        Trip trip = validTrip();
        trip.setDepartMin(1440);
        assertEquals(1, validate(trip).size());
    }

    @Test
    public void midnightDepartureIsValid() {
        Trip trip = validTrip();
        trip.setDepartMin(0);
        assertTrue(validate(trip).isEmpty());
    }

    @Test
    public void lastMinuteOfDayDepartureIsValid() {
        Trip trip = validTrip();
        trip.setDepartMin(1439);
        assertTrue(validate(trip).isEmpty());
    }

    @Test
    public void zeroSeatsIsRejected() {
        Trip trip = validTrip();
        trip.setSeatsTotal(0);
        assertEquals(1, validate(trip).size());
    }

    @Test
    public void fiveSeatsIsRejected() {
        Trip trip = validTrip();
        trip.setSeatsTotal(5);
        assertEquals(1, validate(trip).size());
    }

    @Test
    public void oneSeatIsValid() {
        Trip trip = validTrip();
        trip.setSeatsTotal(1);
        assertTrue(validate(trip).isEmpty());
    }

    @Test
    public void fourSeatsIsValid() {
        Trip trip = validTrip();
        trip.setSeatsTotal(4);
        assertTrue(validate(trip).isEmpty());
    }

    @Test
    public void nullRepeatDaysIsValid() {
        Trip trip = validTrip();
        trip.setRepeatDays(null);
        assertTrue(validate(trip).isEmpty());
    }

    @Test
    public void emptyRepeatDaysIsValid() {
        Trip trip = validTrip();
        trip.setRepeatDays(Collections.<Integer>emptyList());
        assertTrue(validate(trip).isEmpty());
    }

    @Test
    public void repeatDayZeroIsRejected() {
        Trip trip = validTrip();
        trip.setRepeatDays(Collections.singletonList(0));
        assertEquals(1, validate(trip).size());
    }

    @Test
    public void repeatDayEightIsRejected() {
        Trip trip = validTrip();
        trip.setRepeatDays(Collections.singletonList(8));
        assertEquals(1, validate(trip).size());
    }

    @Test
    public void duplicateRepeatDaysAreRejected() {
        Trip trip = validTrip();
        trip.setRepeatDays(Arrays.asList(2, 2));
        assertEquals(1, validate(trip).size());
    }

    @Test
    public void nullRepeatDayIsRejected() {
        Trip trip = validTrip();
        trip.setRepeatDays(Collections.<Integer>singletonList(null));
        assertEquals(1, validate(trip).size());
    }

    @Test
    public void multipleBrokenRulesAreCollected() {
        Trip trip = validTrip();
        trip.setOriginZoneId(null);
        trip.setSeatsTotal(0);
        assertEquals(2, validate(trip).size());
    }

    @Test
    public void nullTripIsRejected() {
        assertEquals(1, TripValidator.validate(null, campusZones(), TODAY, NOW_MIN).size());
    }
}
