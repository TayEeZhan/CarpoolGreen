package com.carpoolgreen.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Unit tests for {@link CostShareCalculator}.
 */
public class CostShareCalculatorTest {

    private static final double DELTA = 0.0001;

    @Test
    public void roundsDownToNearestHalfRinggit() {
        // (12 * 0.25 + 1.60) / (3 + 1) = 1.15, rounded to 1.00
        assertEquals(1.00,
                CostShareCalculator.suggestCostPerPax(12, 0.25, 1.60, 3), DELTA);
    }

    @Test
    public void keepsExactHalfRinggit() {
        // (10 * 0.30 + 0) / (1 + 1) = 1.50
        assertEquals(1.50,
                CostShareCalculator.suggestCostPerPax(10, 0.30, 0, 1), DELTA);
    }

    @Test
    public void roundsUpToNearestHalfRinggit() {
        // (10 * 0.45) / (1 + 1) = 2.25, rounded to 2.50
        assertEquals(2.50,
                CostShareCalculator.suggestCostPerPax(10, 0.45, 0, 1), DELTA);
    }

    @Test
    public void roundsDownBelowTheQuarterMark() {
        // (10 * 0.44) / (1 + 1) = 2.20, rounded to 2.00
        assertEquals(2.00,
                CostShareCalculator.suggestCostPerPax(10, 0.44, 0, 1), DELTA);
    }

    @Test
    public void splitsTollAcrossDriverAndPassengers() {
        // (0 + 3.00) / (2 + 1) = 1.00
        assertEquals(1.00,
                CostShareCalculator.suggestCostPerPax(0, 0.50, 3.00, 2), DELTA);
    }

    @Test
    public void returnsZeroWhenThereIsNoCost() {
        assertEquals(0.00,
                CostShareCalculator.suggestCostPerPax(0, 0.50, 0, 4), DELTA);
    }

    @Test
    public void includesTheDriversOwnShareInTheDivisor() {
        // (10 * 0.30) / (4 + 1) = 0.60, rounded to 0.50
        assertEquals(0.50,
                CostShareCalculator.suggestCostPerPax(10, 0.30, 0, 4), DELTA);
    }

    @Test
    public void maxPassengerSeatsIsFour() {
        assertEquals(4, CostShareCalculator.MAX_PASSENGER_SEATS);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNegativeDistance() {
        CostShareCalculator.suggestCostPerPax(-0.1, 0.30, 0, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNegativeRate() {
        CostShareCalculator.suggestCostPerPax(10, -0.01, 0, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsNegativeToll() {
        CostShareCalculator.suggestCostPerPax(10, 0.30, -0.01, 1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsZeroPassengerSeats() {
        CostShareCalculator.suggestCostPerPax(10, 0.30, 0, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsTooManyPassengerSeats() {
        CostShareCalculator.suggestCostPerPax(
                10, 0.30, 0, CostShareCalculator.MAX_PASSENGER_SEATS + 1);
    }
}
