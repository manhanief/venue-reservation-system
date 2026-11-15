package vrs.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * One-time messages that survive a redirect (Post/Redirect/Get) and are shown as a toast.
 * Set in a servlet, read once by WEB-INF/jspf/toast.jspf.
 */
public final class Flash {

    public static final String KEY = "flash";

    private Flash() {
    }

    public static void success(HttpServletRequest req, String message) {
        put(req, "success", message);
    }

    public static void error(HttpServletRequest req, String message) {
        put(req, "danger", message);
    }

    public static void info(HttpServletRequest req, String message) {
        put(req, "info", message);
    }

    private static void put(HttpServletRequest req, String type, String message) {
        HttpSession s = req.getSession();
        s.setAttribute(KEY, new Message(type, message));
    }

    /** A toast: type is success, danger or info. */
    public record Message(String type, String text) implements java.io.Serializable {
        public String getType() {
            return type;
        }

        public String getText() {
            return text;
        }
    }
}
