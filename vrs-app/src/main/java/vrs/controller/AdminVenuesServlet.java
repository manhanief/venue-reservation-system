package vrs.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import vrs.dao.BlockedPeriodDao;
import vrs.dao.VenueAdminDao;
import vrs.filter.AuthFilter;
import vrs.model.AuthUser;
import vrs.service.BlockedPeriodService;
import vrs.service.BookingException;
import vrs.service.VenueAdminService;
import vrs.util.AdminNav;
import vrs.util.AppClock;
import vrs.util.Flash;
import vrs.util.Validator;

/**
 * /admin/venues : the "Venues" and "Blocked periods" tabs (Flow 3b and 3c).
 *   GET  ?tab=venues|blocked&q=&sort=&dir=&past=1
 *   POST action = saveVenue | deactivate | reactivate | saveBlocked | deleteBlocked   (CSRF-protected)
 * Errors in a modal form show the page again with that modal open (values kept, messages under the fields).
 */
@WebServlet("/admin/venues")
public class AdminVenuesServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(AdminVenuesServlet.class.getName());
    private static final Set<String> SORTS = Set.of("code", "name", "capacity", "status");

    private final VenueAdminDao venueDao = new VenueAdminDao();
    private final BlockedPeriodDao blockedDao = new BlockedPeriodDao();
    private final VenueAdminService venues = new VenueAdminService();
    private final BlockedPeriodService blocked = new BlockedPeriodService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        show(req, res, "blocked".equals(req.getParameter("tab")) ? "blocked" : "venues");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        AuthUser admin = (AuthUser) req.getSession().getAttribute(AuthFilter.SESSION_USER);
        String action = String.valueOf(req.getParameter("action"));
        String tab = action.endsWith("Blocked") ? "blocked" : "venues";
        try {
            switch (action) {
                case "saveVenue": {
                    VenueAdminService.Form f = venueForm(req);
                    try {
                        String code = venues.save(f);
                        Flash.success(req, "Venue " + code + (f.isEdit() ? " updated." : " added.") + " Changes are visible to applicants now.");
                    } catch (BookingException e) {
                        req.setAttribute("venueForm", f);
                        req.setAttribute("venueErrors", e.getFieldErrors());
                        req.setAttribute("venueAlert", e.getMessage());
                        req.setAttribute("openModal", "venueModal");
                        show(req, res, "venues");
                        return;
                    }
                    break;
                }
                case "deactivate":
                case "reactivate": {
                    Integer id = Validator.toInt(req.getParameter("venueId"));
                    if (id == null) throw new BookingException("This venue no longer exists.");
                    boolean on = "reactivate".equals(action);
                    venues.setActive(id, on);
                    Flash.success(req, on ? "Venue reactivated. Applicants can book it again."
                                          : "Venue deactivated. It no longer appears in venue search and cannot be booked.");
                    break;
                }
                case "saveBlocked": {
                    BlockedPeriodService.Form f = new BlockedPeriodService.Form(req.getParameter("blockedId"), req.getParameter("venueId"),
                            req.getParameter("start"), req.getParameter("end"), Validator.clean(req.getParameter("reason"), 255));
                    try {
                        blocked.save(admin.getId(), f);
                        Flash.success(req, "Blocked period " + (f.isEdit() ? "updated." : "added.") + " The venue cannot be booked during that time.");
                    } catch (BookingException e) {
                        req.setAttribute("blockedForm", f);
                        req.setAttribute("blockedErrors", e.getFieldErrors());
                        req.setAttribute("blockedAlert", e.getMessage());
                        req.setAttribute("openModal", "blockedModal");
                        show(req, res, "blocked");
                        return;
                    }
                    break;
                }
                case "deleteBlocked": {
                    Integer id = Validator.toInt(req.getParameter("blockedId"));
                    if (id == null) throw new BookingException("This blocked period no longer exists.");
                    blocked.delete(id);
                    Flash.success(req, "Blocked period #" + id + " deleted. The time is bookable again.");
                    break;
                }
                default:
                    throw new BookingException("Unknown action.");
            }
        } catch (BookingException e) {
            Flash.error(req, e.getMessage());
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Admin venues action " + action + " failed", e);
            Flash.error(req, "The change could not be saved because of a system problem. Nothing was changed. Please try again.");
        }
        res.sendRedirect(req.getContextPath() + "/admin/venues" + ("blocked".equals(tab) ? "?tab=blocked" : ""));
    }

    private static VenueAdminService.Form venueForm(HttpServletRequest req) {
        return new VenueAdminService.Form(req.getParameter("venueId"),
                Validator.clean(req.getParameter("code"), 20), Validator.clean(req.getParameter("name"), 100),
                Validator.clean(req.getParameter("location"), 150), Validator.clean(req.getParameter("capacity"), 6),
                Validator.clean(req.getParameter("facilities"), 255), Validator.clean(req.getParameter("description"), 500),
                req.getParameter("active") != null);
    }

    private void show(HttpServletRequest req, HttpServletResponse res, String tab) throws ServletException, IOException {
        String q = Validator.clean(req.getParameter("q"), 60);
        String sortParam = String.valueOf(req.getParameter("sort"));
        String sort = SORTS.contains(sortParam) ? sortParam : "code";
        boolean asc = !"desc".equals(req.getParameter("dir"));
        boolean showPast = "1".equals(req.getParameter("past"));
        try {
            AdminNav.put(req);
            req.setAttribute("venues", venueDao.findAll("venues".equals(tab) ? q : null, sort, asc, AppClock.now()));
            req.setAttribute("allVenues", venueDao.findAll(null, "code", true, AppClock.now()));
            req.setAttribute("blocked", blockedDao.findAll(!showPast, AppClock.now()));
        } catch (SQLException e) {
            throw new ServletException("Could not load venues", e);
        }
        req.setAttribute("tab", tab);
        req.setAttribute("q", q);
        req.setAttribute("sort", sort);
        req.setAttribute("dir", asc ? "asc" : "desc");
        req.setAttribute("showPast", showPast);
        req.setAttribute("keepParams", "venues".equals(tab) && !q.isEmpty() ? Map.of("q", q) : Map.of());
        req.setAttribute("minDateTime", AppClock.today() + "T00:00");
        req.getRequestDispatcher("/WEB-INF/views/admin/venues.jsp").forward(req, res);
    }
}
