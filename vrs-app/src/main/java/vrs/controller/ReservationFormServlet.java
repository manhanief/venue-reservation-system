package vrs.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import vrs.dao.VenueDao;
import vrs.filter.AuthFilter;
import vrs.model.AuthUser;
import vrs.model.Venue;
import vrs.service.AvailabilityService;
import vrs.service.BookingException;
import vrs.service.ReservationService;
import vrs.service.SlotRequest;
import vrs.util.Flash;
import vrs.util.Validator;

/**
 * /reservations/new : the 3-step booking form (Flow 2, steps 2.16–2.25).
 *   GET              step 2 "Details" for a slot chosen on the venue page
 *   POST step=review step 3 "Review" (after server validation of the details)
 *   POST step=edit   back to step 2 with the typed values
 *   POST step=submit create the Pending reservation (transaction + re-check), then go to My Reservations
 */
@WebServlet("/reservations/new")
public class ReservationFormServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(ReservationFormServlet.class.getName());
    private static final String VIEW = "/WEB-INF/views/applicant/reservation_form.jsp";

    private final VenueDao venueDao = new VenueDao();
    private final AvailabilityService availability = new AvailabilityService();
    private final ReservationService reservations = new ReservationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            Venue v = loadVenue(req, res);
            if (v == null) {
                return;
            }
            SlotRequest slot = slotFrom(req, v);
            if (!slot.isValid() || !availability.dayView(v.getId(), slot.getDate(), slot).isAvailable()) {
                Flash.error(req, "Sorry, that time was just taken. Please check availability again and pick another time.");
                res.sendRedirect(detailUrl(req, v, slot));
                return;
            }
            show(req, res, v, slot, "details", "", "", Map.of(), null);
        } catch (SQLException e) {
            throw new ServletException("Could not open the booking form", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        AuthUser user = (AuthUser) req.getSession().getAttribute(AuthFilter.SESSION_USER);
        String step = req.getParameter("step");
        String activity = Validator.clean(req.getParameter("activityName"), 150);
        String purpose = Validator.clean(req.getParameter("purpose"), 500);
        try {
            Venue v = loadVenue(req, res);
            if (v == null) {
                return;
            }
            SlotRequest slot = slotFrom(req, v);

            if ("review".equals(step)) {
                Map<String, String> errors = ReservationService.validateDetails(activity, purpose);
                if (!slot.isValid()) {
                    res.sendRedirect(detailUrl(req, v, slot));
                    return;
                }
                if (!errors.isEmpty()) {
                    show(req, res, v, slot, "details", activity, purpose, errors,
                         "Almost there. Please check the highlighted field" + (errors.size() > 1 ? "s" : "") + " and try again.");
                } else {
                    show(req, res, v, slot, "review", activity, purpose, Map.of(), null);
                }
                return;
            }
            if ("submit".equals(step)) {
                try {
                    long id = reservations.submit(user.getId(), v.getId(), slot, activity, purpose);
                    Flash.success(req, "Request #" + id + " is sent! It is Pending for now, and the administrator's decision will show up here.");
                    res.sendRedirect(req.getContextPath() + "/my-reservations?highlight=" + id);
                } catch (BookingException e) {
                    show(req, res, v, slot, "details", activity, purpose, e.getFieldErrors(), e.getMessage());
                } catch (SQLException e) {
                    LOG.log(Level.SEVERE, "Could not save reservation", e);
                    show(req, res, v, slot, "details", activity, purpose, Map.of(),
                         "Sorry, something went wrong on our side. Nothing was saved, so please try again.");
                }
                return;
            }
            // step=edit (or anything else): back to the details step with what was typed
            show(req, res, v, slot, "details", activity, purpose, Map.of(), null);
        } catch (SQLException e) {
            throw new ServletException("Could not process the booking form", e);
        }
    }

    private Venue loadVenue(HttpServletRequest req, HttpServletResponse res) throws SQLException, IOException {
        Integer id = Validator.toInt(req.getParameter("venueId"));
        Optional<Venue> v = id == null ? Optional.empty() : venueDao.findById(id);
        if (v.isEmpty() || !v.get().isActive()) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return null;
        }
        return v.get();
    }

    private static SlotRequest slotFrom(HttpServletRequest req, Venue v) {
        return SlotRequest.of(req.getParameter("date"), req.getParameter("start"), req.getParameter("end"),
                req.getParameter("attendees"), v.getCapacity());
    }

    private static String detailUrl(HttpServletRequest req, Venue v, SlotRequest s) {
        return req.getContextPath() + "/venues/detail?id=" + v.getId()
                + "&date=" + enc(s.getDateText()) + "&start=" + enc(s.getStartText())
                + "&end=" + enc(s.getEndText()) + "&attendees=" + enc(s.getAttendeesText());
    }

    private static String enc(String s) {
        return URLEncoder.encode(s == null ? "" : s, StandardCharsets.UTF_8);
    }

    private static void show(HttpServletRequest req, HttpServletResponse res, Venue v, SlotRequest slot, String step,
                             String activity, String purpose, Map<String, String> errors, String alert)
            throws ServletException, IOException {
        req.setAttribute("venue", v);
        req.setAttribute("slot", slot);
        req.setAttribute("step", step);
        req.setAttribute("activityName", activity);
        req.setAttribute("purpose", purpose);
        req.setAttribute("errors", errors);
        req.setAttribute("alert", alert);
        req.getRequestDispatcher(VIEW).forward(req, res);
    }
}
