package vrs.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import vrs.dao.AdminDao;
import vrs.filter.AuthFilter;
import vrs.model.AuthUser;
import vrs.model.Reservation;
import vrs.service.AdminBookingService;
import vrs.service.BookingException;
import vrs.util.AppClock;
import vrs.util.Flash;
import vrs.util.Validator;

/**
 * /admin/bookings : upcoming Approved bookings, with Cancel (Flow 3a).
 *   GET  ?q=                         list (soonest first), optional search
 *   POST action=cancel               cancel one booking with a reason (CSRF-protected), then back to the list
 */
@WebServlet("/admin/bookings")
public class AdminBookingsServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(AdminBookingsServlet.class.getName());

    private final AdminDao adminDao = new AdminDao();
    private final AdminBookingService service = new AdminBookingService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        show(req, res, null, null, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        AuthUser admin = (AuthUser) req.getSession().getAttribute(AuthFilter.SESSION_USER);
        Integer id = Validator.toInt(req.getParameter("reservationId"));
        String reason = Validator.clean(req.getParameter("cancelReason"), 255);
        try {
            if (id == null || !"cancel".equals(req.getParameter("action"))) {
                throw new BookingException("Sorry, we could not find that booking.");
            }
            Reservation r = service.cancel(admin.getId(), id, reason);
            Flash.success(req, "Booking #" + id + " is cancelled. " + r.getActivityName()
                    + " is removed and the applicant will see your reason.");
            res.sendRedirect(req.getContextPath() + "/admin/bookings");
        } catch (BookingException e) {
            if (id != null && e.getMessage().startsWith("Please give a reason")) {
                // Show the list again with the Cancel modal open and the message under the field
                show(req, res, id, e.getMessage(), reason);
                return;
            }
            Flash.error(req, e.getMessage());
            res.sendRedirect(req.getContextPath() + "/admin/bookings");
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Cancelling booking " + id + " failed", e);
            Flash.error(req, "Sorry, something went wrong on our side. Nothing was changed, so please try again.");
            res.sendRedirect(req.getContextPath() + "/admin/bookings");
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse res, Integer cancelId, String cancelError, String cancelReason)
            throws ServletException, IOException {
        String q = Validator.clean(req.getParameter("q"), 60);
        try {
            req.setAttribute("bookings", adminDao.findUpcomingBookings(q, AppClock.now()));
            if (cancelId != null) {
                req.setAttribute("cancelBooking", adminDao.findDetail(cancelId).orElse(null));
            }
        } catch (SQLException e) {
            throw new ServletException("Could not load bookings", e);
        }
        req.setAttribute("q", q);
        req.setAttribute("cancelError", cancelError);
        req.setAttribute("cancelReason", cancelReason);
        req.getRequestDispatcher("/WEB-INF/views/admin/bookings.jsp").forward(req, res);
    }
}
