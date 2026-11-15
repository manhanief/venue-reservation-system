package vrs.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import vrs.filter.AuthFilter;
import vrs.model.AuthUser;
import vrs.service.BookingException;
import vrs.service.ReservationService;
import vrs.util.Flash;
import vrs.util.Validator;

/** POST /reservations/cancel (reservationId, cancelReason): Flow 2, steps 2.29–2.37. */
@WebServlet("/reservations/cancel")
public class CancelReservationServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(CancelReservationServlet.class.getName());
    private final ReservationService reservations = new ReservationService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        AuthUser user = (AuthUser) req.getSession().getAttribute(AuthFilter.SESSION_USER);
        Integer id = Validator.toInt(req.getParameter("reservationId"));
        try {
            if (id == null) {
                throw new BookingException("Reservation not found.");
            }
            reservations.cancel(user.getId(), id, req.getParameter("cancelReason"));
            Flash.success(req, "Reservation #" + id + " cancelled. The time slot has been released.");
        } catch (BookingException e) {
            Flash.error(req, e.getMessage());
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Could not cancel reservation " + id, e);
            Flash.error(req, "The reservation could not be cancelled because of a system problem. Nothing was changed. Please try again.");
        }
        res.sendRedirect(req.getContextPath() + "/my-reservations" + safeQuery(req.getParameter("returnQuery")));
    }

    /** Keeps the list's filters after the redirect; only simple query characters are allowed. */
    private static String safeQuery(String q) {
        if (q == null || q.isEmpty() || q.length() > 200 || !q.matches("[A-Za-z0-9=&%+._-]*")) {
            return "";
        }
        return "?" + q;
    }
}
