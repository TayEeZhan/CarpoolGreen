package com.carpoolgreen.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Unit tests for {@link TimeUtil}.
 */
public class TimeUtilTest {

    @Test
    public void convertsMidnightToZero() {
        assertEquals(0, TimeUtil.toDepartMin(0, 0));
    }

    @Test
    public void convertsMorningTimeToMinutesAfterMidnight() {
        assertEquals(460, TimeUtil.toDepartMin(7, 40));
    }

    @Test
    public void convertsLastMinuteOfDay() {
        assertEquals(1439, TimeUtil.toDepartMin(23, 59));
    }

    @Test
    public void formatsMidnight() {
        assertEquals("00:00", TimeUtil.formatDepartMin(0));
    }

    @Test
    public void formatsMorningTimeWithLeadingZeros() {
        assertEquals("07:40", TimeUtil.formatDepartMin(460));
    }

    @Test
    public void formatsSingleDigitMinutesWithLeadingZero() {
        assertEquals("07:05", TimeUtil.formatDepartMin(425));
    }

    @Test
    public void formatsLastMinuteOfDay() {
        assertEquals("23:59", TimeUtil.formatDepartMin(1439));
    }

    @Test
    public void roundTripsThroughMinutes() {
        assertEquals("07:40", TimeUtil.formatDepartMin(TimeUtil.toDepartMin(7, 40)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsHourBelowZero() {
        TimeUtil.toDepartMin(-1, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsHourAboveTwentyThree() {
        TimeUtil.toDepartMin(24, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMinuteBelowZero() {
        TimeUtil.toDepartMin(0, -1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsMinuteAboveFiftyNine() {
        TimeUtil.toDepartMin(0, 60);
    }

    @Test(expected = IllegalArgumentException.class)
    public void formatRejectsNegativeMinutes() {
        TimeUtil.formatDepartMin(-1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void formatRejectsFullDay() {
        TimeUtil.formatDepartMin(1440);
    }
}
