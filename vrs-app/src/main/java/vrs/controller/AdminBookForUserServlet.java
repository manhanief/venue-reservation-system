package vrs.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import vrs.dao.UserAdminDao;
import vrs.dao.VenueDao;
import vrs.filter.AuthFilter;
import vrs.model.AuthUser;
import vrs.model.Reservation;
import vrs.model.User;
import vrs.model.Venue;
import vrs.service.AdminBookingService;
import vrs.service.AdminBookingService.BookingResult;
import vrs.service.AdminBookingService.ClashException;
import vrs.service.BookingException;
import vrs.service.SlotRequest;
import vrs.util.AppClock;
import vrs.util.Flash;
import vrs.util.Validator;

/**
 * /admin/bookings/new : an administrator books a venue for an applicant (Flow 3a).
 *   GET              empty form (optional ?venueId=&date= to pre-fill)
 *   POST             check and save. If the time is already booked, the form comes back listing those bookings and
 *                    asks for a reason; saving again cancels them and creates the new booking in one transaction.
 */
@WebServlet("/admin/bookings/new")
public class AdminBookForUserServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(AdminBookForUserServlet.class.getName());
    private static final String VIEW = "/WEB-INF/views/admin/book_form.jsp";

    private final VenueDao venueDao = new VenueDao();
    private final UserAdminDao userDao = new UserAdminDao();
    private final AdminBookingService service = new AdminBookingService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("venueId", Validator.clean(req.getParameter("venueId"), 10));
        form.put("date", Validator.clean(req.getParameter("date"), 10));
        show(req, res, form, Map.of(), null, List.of());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        AuthUser admin = (AuthUser) req.getSession().getAttribute(AuthFilter.SESSION_USER);
        Map<String, String> form = new LinkedHashMap<>();
        for (String f : new String[] {"applicantId", "venueId", "date", "start", "end", "attendees"}) {
            form.put(f, Validator.clean(req.getParameter(f), 10));
        }
        form.put("activityName", Validator.clean(req.getParameter("activityName"), 150));
        form.put("purpose", Validator.clean(req.getParameter("purpose"), 500));
        form.put("replaceReason", Validator.clean(req.getParameter("replaceReason"), 255));
        Set<Long> confirmed = new LinkedHashSet<>();
        String[] ids = req.getParameterValues("confirmId");
        if (ids != null) {
            for (String s : ids) {
                Integer i = Validator.toInt(s);
                if (i != null) confirmed.add(i.longValue());
            }
        }

        try {
            Integer venueId = Validator.toInt(form.get("venueId"));
            Optional<Venue> venue = venueId == null ? Optional.empty() : venueDao.findById(venueId);
            if (venue.isEmpty() || !venue.get().isActive()) {
                show(req, res, form, Map.of("venueId", "Choose an active venue."),
                        "Almost there. Please check the highlighted fields.", List.of());
                return;
            }
            SlotRequest slot = SlotRequest.of(form.get("date"), form.get("start"), form.get("end"),
                    form.get("attendees"), venue.get().getCapacity());
            Integer applicantId = Validator.toInt(form.get("applicantId"));
            BookingResult r = service.bookForUser(admin.getId(), applicantId == null ? null : applicantId.longValue(),
                    venue.get(), slot, form.get("activityName"), form.get("purpose"), form.get("replaceReason"), confirmed);
            String cancelled = r.cancelled().isEmpty() ? "" : " Cancelled to make room: "
                    + r.cancelled().stream().map(c -> "#" + c.getId()).collect(Collectors.joining(", ")) + ".";
            Flash.success(req, "Booking #" + r.id() + " is confirmed for " + applicantName(applicantId) + "." + cancelled);
            res.sendRedirect(req.getContextPath() + "/admin/bookings");
        } catch (ClashException e) {
            show(req, res, form, Map.of(), e.getMessage(), e.getClashes());
        } catch (BookingException e) {
            show(req, res, form, e.getFieldErrors(), e.getMessage(), List.of());
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Admin booking failed", e);
            show(req, res, form, Map.of(), "Sorry, something went wrong on our side. Nothing was saved, so please try again.", List.of());
        }
    }

    private String applicantName(Integer id) throws SQLException {
        return id == null ? "the applicant" : userDao.findById(id).map(User::getFullName).orElse("the applicant");
    }

    private void show(HttpServletRequest req, HttpServletResponse res, Map<String, String> form, Map<String, String> errors,
                      String alert, List<Reservation> clashes) throws ServletException, IOException {
        try {
            req.setAttribute("applicants", userDao.findAll(null, User.ROLE_APPLICANT, "name", true).stream()
                    .filter(User::isActive).toList());
            req.setAttribute("venues", venueDao.searchActive(null, null));
        } catch (SQLException e) {
            throw new ServletException("Could not open the booking form", e);
        }
        req.setAttribute("form", form);
        req.setAttribute("errors", errors);
        req.setAttribute("alert", alert);
        req.setAttribute("clashes", clashes);
        req.setAttribute("today", AppClock.today().toString());
        req.getRequestDispatcher(VIEW).forward(req, res);
    }
}
