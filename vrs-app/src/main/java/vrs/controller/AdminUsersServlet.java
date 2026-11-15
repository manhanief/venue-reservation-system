package vrs.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import vrs.dao.UserAdminDao;
import vrs.filter.AuthFilter;
import vrs.model.AuthUser;
import vrs.model.User;
import vrs.service.BookingException;
import vrs.service.UserAdminService;
import vrs.util.AdminNav;
import vrs.util.Flash;
import vrs.util.Validator;

/**
 * /admin/users : account management (administrators only; there is no self-registration).
 *   GET  ?q=&role=&sort=&dir=
 *   POST action = saveUser | resetPassword | deactivate | reactivate   (CSRF-protected)
 */
@WebServlet("/admin/users")
public class AdminUsersServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(AdminUsersServlet.class.getName());
    private static final Set<String> SORTS = Set.of("name", "email", "role", "status", "created");

    private final UserAdminDao dao = new UserAdminDao();
    private final UserAdminService users = new UserAdminService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        show(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        AuthUser admin = (AuthUser) req.getSession().getAttribute(AuthFilter.SESSION_USER);
        String action = String.valueOf(req.getParameter("action"));
        Integer id = Validator.toInt(req.getParameter("userId"));
        try {
            switch (action) {
                case "saveUser": {
                    UserAdminService.Form f = new UserAdminService.Form(req.getParameter("userId"),
                            Validator.clean(req.getParameter("fullName"), 100), Validator.clean(req.getParameter("email"), 120),
                            Validator.clean(req.getParameter("phone"), 20), req.getParameter("role"), req.getParameter("active") != null);
                    try {
                        users.save(admin.getId(), f, req.getParameter("password"), req.getParameter("confirmPassword"));
                        Flash.success(req, f.isEdit() ? "Account " + f.email().trim().toLowerCase() + " updated."
                                : "Account " + f.email().trim().toLowerCase() + " created. Give the user their first password securely.");
                    } catch (BookingException e) {
                        req.setAttribute("userForm", f);
                        req.setAttribute("userErrors", e.getFieldErrors());
                        req.setAttribute("userAlert", e.getMessage());
                        req.setAttribute("openModal", "userModal");
                        show(req, res);
                        return;
                    }
                    break;
                }
                case "resetPassword": {
                    if (id == null) throw new BookingException("This account no longer exists.");
                    try {
                        users.resetPassword(id, req.getParameter("password"), req.getParameter("confirmPassword"));
                        Flash.success(req, "Password changed. The user can log in with the new password now.");
                    } catch (BookingException e) {
                        req.setAttribute("resetUserId", id);
                        req.setAttribute("resetError", e.getFieldErrors().getOrDefault("password", e.getMessage()));
                        req.setAttribute("openModal", "passwordModal");
                        show(req, res);
                        return;
                    }
                    break;
                }
                case "deactivate":
                case "reactivate": {
                    if (id == null) throw new BookingException("This account no longer exists.");
                    boolean on = "reactivate".equals(action);
                    users.setActive(admin.getId(), id, on);
                    Flash.success(req, on ? "Account reactivated. The user can log in again."
                                          : "Account deactivated. The user can no longer log in.");
                    break;
                }
                default:
                    throw new BookingException("Unknown action.");
            }
        } catch (BookingException e) {
            Flash.error(req, e.getMessage());
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Admin users action " + action + " failed", e);
            Flash.error(req, "The change could not be saved because of a system problem. Nothing was changed. Please try again.");
        }
        res.sendRedirect(req.getContextPath() + "/admin/users");
    }

    private void show(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String q = Validator.clean(req.getParameter("q"), 60);
        String roleParam = String.valueOf(req.getParameter("role"));
        String role = User.ROLE_ADMIN.equals(roleParam) || User.ROLE_APPLICANT.equals(roleParam) ? roleParam : null;
        String sortParam = String.valueOf(req.getParameter("sort"));
        String sort = SORTS.contains(sortParam) ? sortParam : "name";
        boolean asc = !"desc".equals(req.getParameter("dir"));
        try {
            AdminNav.put(req);
            req.setAttribute("users", dao.findAll(q, role, sort, asc));
            req.setAttribute("allCount", dao.findAll(null, null, "name", true).size());
            Integer resetId = (Integer) req.getAttribute("resetUserId");
            if (resetId != null) {
                dao.findById(resetId).ifPresent(u -> req.setAttribute("resetUser", u));
            }
        } catch (SQLException e) {
            throw new ServletException("Could not load accounts", e);
        }
        Map<String, String> keep = new LinkedHashMap<>();
        if (!q.isEmpty()) keep.put("q", q);
        if (role != null) keep.put("role", role);
        req.setAttribute("q", q);
        req.setAttribute("role", role == null ? "" : role);
        req.setAttribute("sort", sort);
        req.setAttribute("dir", asc ? "asc" : "desc");
        req.setAttribute("keepParams", keep);
        req.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(req, res);
    }
}
