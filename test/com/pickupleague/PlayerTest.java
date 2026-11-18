package com.pickupleague;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for the age and eligibility logic on {@link Player}.
 * Dates are built relative to today so the tests never go stale.
 */
public class PlayerTest {

    private Player playerBornOn(LocalDate dob) {
        return new Player(1, "Test", "Player", dob, "Soccer", 10, 5, "Pending");
    }

    private Player playerAged(int years) {
        return playerBornOn(LocalDate.now().minusYears(years));
    }

    @Test
    public void calculateAge_onBirthday_countsFullYears() {
        assertEquals(20, playerAged(20).calculateAge());
    }

    @Test
    public void calculateAge_dayBeforeBirthday_isStillPreviousYear() {
        Player p = playerBornOn(LocalDate.now().minusYears(20).plusDays(1));
        assertEquals(19, p.calculateAge());
    }

    @Test
    public void determineEligibility_insideRange_isEligible() {
        assertEquals("Eligible", playerAged(25).determineEligibility(16, 40));
    }

    @Test
    public void determineEligibility_atBothBoundaries_isEligible() {
        assertEquals("Eligible", playerAged(16).determineEligibility(16, 40));
        assertEquals("Eligible", playerAged(40).determineEligibility(16, 40));
    }

    @Test
    public void determineEligibility_belowRange_isUnderage() {
        assertEquals("Ineligible - Underage", playerAged(15).determineEligibility(16, 40));
    }

    @Test
    public void determineEligibility_aboveRange_isOverage() {
        assertEquals("Ineligible - Overage", playerAged(41).determineEligibility(16, 40));
    }
}
