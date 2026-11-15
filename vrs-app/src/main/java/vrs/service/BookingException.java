package vrs.service;

import java.util.Map;

/**
 * A business rule was broken (invalid input, slot taken, not allowed to cancel...).
 * The message is safe to show to the user; fieldErrors maps form field names to messages.
 */
public class BookingException extends Exception {

    private static final long serialVersionUID = 1L;
    private final transient Map<String, String> fieldErrors;

    public BookingException(String message) {
        this(message, Map.of());
    }

    public BookingException(String message, Map<String, String> fieldErrors) {
        super(message);
        this.fieldErrors = fieldErrors;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
