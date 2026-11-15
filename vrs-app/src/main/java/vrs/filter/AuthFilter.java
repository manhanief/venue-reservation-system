package vrs.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import vrs.dao.UserDao;
import vrs.model.AuthUser;

/**
 * Guards every URL except the login page, static assets and error pages (Flow 1, steps 1.18–1.22).
 *  - no session          -> redirect to /login (with "session expired" if the old session timed out)
 *  - /admin/*            -> Administrator only, otherwise 403
 *  - applicant pages     -> Applicant only, otherwise 403
 */
public class AuthFilter extends HttpFilter {

    public static final String SESSION_USER = "authUser";

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (isPublic(path)) {
            chain.doFilter(req, res);
            return;
        }

        HttpSession session = req.getSession(false);
        AuthUser user = session == null ? null : (AuthUser) session.getAttribute(SESSION_USER);
        if (user == null) {
            boolean expired = req.getRequestedSessionId() != null && !req.isRequestedSessionIdValid();
            res.sendRedirect(req.getContextPath() + "/login" + (expired ? "?expired=1" : ""));
            return;
        }

        // An administrator may have deactivated this account or changed its role since login:
        // then the old session must not keep working.
        try {
            String now = new UserDao().statusAndRole(user.getId()).orElse("");
            if (!now.equals("Active|" + user.getRole())) {
                session.invalidate();
                res.sendRedirect(req.getContextPath() + "/login?changed=1");
                return;
            }
        } catch (SQLException e) {
            throw new ServletException("Could not check the account", e);
        }

        if (path.startsWith("/admin") && !user.isAdmin()) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (isApplicantPath(path) && !user.isApplicant()) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(req, res);
    }

    private static boolean isPublic(String path) {
        return path.equals("/login")
            || path.startsWith("/assets/")
            || path.startsWith("/WEB-INF/views/error/")
            || path.equals("/favicon.ico");
    }

    private static boolean isApplicantPath(String path) {
        return path.startsWith("/venues") || path.startsWith("/reservations") || path.startsWith("/my-reservations");
    }
}
