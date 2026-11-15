package vrs.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** POST /logout (with CSRF token): end the session and go back to the login page (Flow 1, 1.24–1.26). */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession s = req.getSession(false);
        if (s != null) {
            s.invalidate();
        }
        // Clear the session cookie too, so the next visit is a clean "please log in", not "session expired"
        Cookie gone = new Cookie("JSESSIONID", "");
        gone.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
        gone.setMaxAge(0);
        gone.setHttpOnly(true);
        res.addCookie(gone);
        res.sendRedirect(req.getContextPath() + "/login?loggedout=1");
    }
}
