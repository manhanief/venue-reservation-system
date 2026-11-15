package vrs.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import vrs.filter.AuthFilter;
import vrs.filter.CsrfFilter;
import vrs.model.AuthUser;
import vrs.service.AuthService;
import vrs.util.Validator;

/** GET shows the login page, POST checks the credentials (Flow 1, steps 1.3–1.17). */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(LoginServlet.class.getName());
    private static final String VIEW = "/WEB-INF/views/login.jsp";
    /** 15 minutes, also set in web.xml. */
    private static final int SESSION_SECONDS = 15 * 60;

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession s = req.getSession(false);
        AuthUser user = s == null ? null : (AuthUser) s.getAttribute(AuthFilter.SESSION_USER);
        if (user != null) {
            redirectHome(req, res, user);
            return;
        }
        if (req.getParameter("expired") != null) {
            req.setAttribute("notice", "expired");
        } else if (req.getParameter("changed") != null) {
            req.setAttribute("notice", "changed");
        } else if (req.getParameter("loggedout") != null) {
            req.setAttribute("notice", "loggedout");
        }
        req.getRequestDispatcher(VIEW).forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String email = Validator.clean(req.getParameter("email"), 120);
        String password = req.getParameter("password");

        // 1. Server-side validation (the browser checks the same rules first)
        Map<String, String> errors = new LinkedHashMap<>();
        if (!Validator.isEmail(email)) {
            errors.put("email", "Enter a valid email address, e.g. name@student.example.edu.my.");
        }
        if (Validator.isBlank(password)) {
            errors.put("password", "Password is required.");
        }
        req.setAttribute("email", email);
        if (!errors.isEmpty()) {
            req.setAttribute("errors", errors);
            req.getRequestDispatcher(VIEW).forward(req, res);
            return;
        }

        // 2. Check the credentials and account status
        AuthService.LoginResult result;
        try {
            result = authService.login(email, password);
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Login failed because of a database error", e);
            req.setAttribute("alert", "dberror");
            req.getRequestDispatcher(VIEW).forward(req, res);
            return;
        }
        if (result.outcome() != AuthService.Outcome.OK) {
            req.setAttribute("alert", result.outcome() == AuthService.Outcome.INACTIVE ? "inactive" : "invalid");
            req.getRequestDispatcher(VIEW).forward(req, res);
            return;
        }

        // 3. New session (prevents session fixation), store the user, 15-minute timeout
        HttpSession old = req.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        HttpSession session = req.getSession(true);
        session.setMaxInactiveInterval(SESSION_SECONDS);
        AuthUser user = AuthUser.of(result.user());
        session.setAttribute(AuthFilter.SESSION_USER, user);
        CsrfFilter.tokenFor(session);
        redirectHome(req, res, user);
    }

    static void redirectHome(HttpServletRequest req, HttpServletResponse res, AuthUser user) throws IOException {
        res.sendRedirect(req.getContextPath() + (user.isAdmin() ? "/admin/dashboard" : "/venues"));
    }
}
