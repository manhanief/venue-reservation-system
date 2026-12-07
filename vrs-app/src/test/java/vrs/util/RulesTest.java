package vrs.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import vrs.model.AuthUser;
import vrs.model.BusySlot;

/** Unit tests for the rules that do not need a database. */
class RulesTest {

    private static LocalDateTime t(String hhmm) {
        return LocalDateTime.parse("2026-11-25T" + hhmm);
    }

    @Test
    void overlapRuleMatchesTheSeedExample() {
        // A 15:00-18:00 booking against approved #1 (14:00-17:00) -> clash
        assertTrue(BusySlot.overlaps(t("15:00"), t("18:00"), t("14:00"), t("17:00")));
        // Touching ranges do not clash: #13 (17:00-20:00) right after #1
        assertFalse(BusySlot.overlaps(t("17:00"), t("20:00"), t("14:00"), t("17:00")));
        assertFalse(BusySlot.overlaps(t("12:00"), t("14:00"), t("14:00"), t("17:00")));
        // Inside and around
        assertTrue(BusySlot.overlaps(t("14:30"), t("15:00"), t("14:00"), t("17:00")));
        assertTrue(BusySlot.overlaps(t("13:00"), t("18:00"), t("14:00"), t("17:00")));
    }

    @Test
    void emailValidation() {
        assertTrue(Validator.isEmail("aina@student.example.edu.my"));
        assertFalse(Validator.isEmail("aina@student"));
        assertFalse(Validator.isEmail("not an email"));
        assertFalse(Validator.isEmail(null));
    }

    @Test
    void numberAndDateParsing() {
        assertEquals(40, Validator.toInt(" 40 "));
        assertNull(Validator.toInt("abc"));
        assertNull(Validator.toInt(""));
        assertEquals("2026-11-20", Validator.toDate("2026-11-20").toString());
        assertNull(Validator.toDate("20/11/2026"));
    }

    @Test
    void initialsIgnoreTheDummyTag() {
        assertEquals("AS", new AuthUser(3, "Aina Sofea (dummy)", "a@x.my", "Applicant").getInitials());
        assertEquals("NH", new AuthUser(1, "Nurul Huda (dummy)", "n@x.my", "Administrator").getInitials());
    }
}
