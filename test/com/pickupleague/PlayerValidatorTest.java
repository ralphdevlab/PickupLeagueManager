package com.pickupleague;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the league's business rules in {@link PlayerValidator}.
 * Each rule has an affirmative test (valid data passes) and a negative test
 * (bad data is rejected with a useful message). No database is involved.
 */
public class PlayerValidatorTest {

    // Same storable age range the app uses in PlayerList
    private final PlayerValidator validator = new PlayerValidator(5, 60);

    private Player player(int id, String first, String last, int age, String sport, int jersey, int team) {
        return new Player(id, first, last, LocalDate.now().minusYears(age), sport, jersey, team, "Pending");
    }

    private Player validPlayer() {
        return player(1, "Ralph", "Alexandre", 22, "Soccer", 10, 5);
    }

    // ---- full validation ----

    @Test
    public void validPlayer_passesEveryRule() {
        assertNull(validator.getValidationError(validPlayer(), List.of()));
    }

    // ---- names ----

    @Test
    public void isNameValid_acceptsLettersAndSpaces() {
        assertTrue(validator.isNameValid("Ralph"));
        assertTrue(validator.isNameValid("Mary Ann"));
        assertTrue(validator.isNameValid("  Ralph  "));
    }

    @Test
    public void isNameValid_rejectsBadNames() {
        assertFalse(validator.isNameValid(null));
        assertFalse(validator.isNameValid(""));
        assertFalse(validator.isNameValid("   "));
        assertFalse(validator.isNameValid("R2D2"));
        assertFalse(validator.isNameValid("O'Neil"));
        assertFalse(validator.isNameValid("A".repeat(41)));
    }

    @Test
    public void badFirstName_isReported() {
        Player p = player(1, "123", "Alexandre", 22, "Soccer", 10, 5);
        assertTrue(validator.getValidationError(p, List.of()).startsWith("first name"));
    }

    @Test
    public void badLastName_isReported() {
        Player p = player(1, "Ralph", "", 22, "Soccer", 10, 5);
        assertTrue(validator.getValidationError(p, List.of()).startsWith("last name"));
    }

    // ---- sport ----

    @Test
    public void sport_isCaseInsensitive() {
        assertNull(validator.getValidationError(player(1, "Ralph", "Alexandre", 22, "basketball", 10, 5), List.of()));
    }

    @Test
    public void unsupportedSport_isRejected() {
        String error = validator.getValidationError(player(1, "Ralph", "Alexandre", 22, "Hockey", 10, 5), List.of());
        assertTrue(error.startsWith("sport"));
    }

    // ---- numeric ranges ----

    @Test
    public void jerseyNumber_outOfRange_isRejected() {
        assertTrue(validator.getValidationError(player(1, "Ralph", "Alexandre", 22, "Soccer", 100, 5), List.of())
                .startsWith("jersey number must be"));
        assertTrue(validator.getValidationError(player(1, "Ralph", "Alexandre", 22, "Soccer", -1, 5), List.of())
                .startsWith("jersey number must be"));
    }

    @Test
    public void jerseyNumber_atBoundaries_isAccepted() {
        assertNull(validator.getValidationError(player(1, "Ralph", "Alexandre", 22, "Soccer", 0, 5), List.of()));
        assertNull(validator.getValidationError(player(1, "Ralph", "Alexandre", 22, "Soccer", 99, 5), List.of()));
    }

    @Test
    public void teamId_outOfRange_isRejected() {
        assertTrue(validator.getValidationError(player(1, "Ralph", "Alexandre", 22, "Soccer", 10, 0), List.of())
                .startsWith("team ID"));
    }

    @Test
    public void playerId_outOfRange_isRejected() {
        assertTrue(validator.getValidationError(player(10000, "Ralph", "Alexandre", 22, "Soccer", 10, 5), List.of())
                .startsWith("player ID"));
    }

    @Test
    public void age_outsideStorableRange_isRejected() {
        assertTrue(validator.getValidationError(player(1, "Ralph", "Alexandre", 3, "Soccer", 10, 5), List.of())
                .contains("age must be between 5 and 60"));
        assertFalse(validator.isAgeValid(player(1, "Ralph", "Alexandre", 61, "Soccer", 10, 5)));
    }

    // ---- jersey uniqueness ----

    @Test
    public void duplicateJerseyOnSameTeam_isRejected() {
        Player existing = player(2, "Other", "Player", 25, "Soccer", 10, 5);
        String error = validator.getValidationError(validPlayer(), List.of(existing));
        assertEquals("jersey number 10 is already taken on team 5.", error);
    }

    @Test
    public void sameJerseyOnDifferentTeam_isAllowed() {
        Player existing = player(2, "Other", "Player", 25, "Soccer", 10, 6);
        assertNull(validator.getValidationError(validPlayer(), List.of(existing)));
    }

    @Test
    public void editingAPlayer_doesNotConflictWithTheirOwnJersey() {
        Player sameIdAlreadyStored = player(1, "Ralph", "Alexandre", 22, "Soccer", 10, 5);
        assertTrue(validator.isJerseyNumberUnique(validPlayer(), List.of(sameIdAlreadyStored)));
    }
}
