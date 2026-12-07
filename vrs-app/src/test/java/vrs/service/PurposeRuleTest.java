package vrs.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

/** The Purpose rule: at least 3 letters and at most 500 characters. */
class PurposeRuleTest {

    private static final String ACTIVITY = "Club committee meeting";

    @Test
    void countsOnlyLetters() {
        assertEquals(0, ReservationService.letterCount(null));
        assertEquals(0, ReservationService.letterCount("   "));
        assertEquals(0, ReservationService.letterCount("123 !?"));
        assertEquals(4, ReservationService.letterCount("Talk"));
        assertEquals(3, ReservationService.letterCount(" a 1 b\nc "));
    }

    @Test
    void threeLettersAreEnough() {
        assertTrue(ReservationService.validateDetails(ACTIVITY, "abc").isEmpty());
        assertTrue(ReservationService.validateDetails(ACTIVITY, "Talk").isEmpty());
    }

    @Test
    void underThreeLettersAreRefusedWithTheCount() {
        Map<String, String> e = ReservationService.validateDetails(ACTIVITY, "A1 b2");
        assertEquals("Purpose needs at least 3 letters (you entered 2).", e.get("purpose"));
        assertEquals("Purpose needs at least 3 letters (you entered 0).",
                ReservationService.validateDetails(ACTIVITY, "2027").get("purpose"));
    }

    @Test
    void emptyAndTooLongAreRefused() {
        assertEquals("Purpose is required.", ReservationService.validateDetails(ACTIVITY, " ").get("purpose"));
        String longText = "word ".repeat(101).trim();   // 504 characters
        assertTrue(ReservationService.validateDetails(ACTIVITY, longText).get("purpose").startsWith("Purpose can be up to 500"));
        assertFalse(ReservationService.validateDetails(ACTIVITY, "word ".repeat(100).trim()).containsKey("purpose"));
    }
}
