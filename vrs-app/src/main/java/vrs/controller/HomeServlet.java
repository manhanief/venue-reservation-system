package vrs.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import vrs.filter.AuthFilter;
import vrs.model.AuthUser;

/** The site root sends each role to its home page (the AuthFilter already required a login). */
@WebServlet("")
public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        AuthUser user = (AuthUser) req.getSession().getAttribute(AuthFilter.SESSION_USER);
        LoginServlet.redirectHome(req, res, user);
    }
}
