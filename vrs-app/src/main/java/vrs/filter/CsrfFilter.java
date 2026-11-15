package vrs.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.nio.charset.StandardCharsets;

/**
 * CSRF protection: every session gets a random token; every POST must send it back
 * in the hidden field "csrfToken" (WEB-INF/jspf/csrf.jspf), otherwise 403.
 */
public class CsrfFilter extends HttpFilter {

    public static final String TOKEN = "csrfToken";
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        if (req.getRequestURI().startsWith(req.getContextPath() + "/assets/")) {
            chain.doFilter(req, res);              // static files: no session needed
            return;
        }
        HttpSession session = req.getSession();   // the login page needs a token too
        String expected = tokenFor(session);

        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String sent = req.getParameter(TOKEN);
            if (sent == null || !MessageDigest.isEqual(sent.getBytes(StandardCharsets.UTF_8),
                                                       expected.getBytes(StandardCharsets.UTF_8))) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or missing form token. Reload the page and try again.");
                return;
            }
        }
        chain.doFilter(req, res);
    }

    /** Returns the session's token, creating it the first time. */
    public static String tokenFor(HttpSession session) {
        String t = (String) session.getAttribute(TOKEN);
        if (t == null) {
            byte[] b = new byte[32];
            RANDOM.nextBytes(b);
            t = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
            session.setAttribute(TOKEN, t);
        }
        return t;
    }
}
