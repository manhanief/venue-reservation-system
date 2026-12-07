package vrs.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import vrs.dao.ReservationDao;
import vrs.filter.AuthFilter;
import vrs.model.AuthUser;
import vrs.model.Venue;
import vrs.service.VenueService;
import vrs.util.AppClock;
import vrs.util.Validator;

/** GET /venues?keyword=&minCapacity=&date= : applicant home (Flow 2, steps 2.2–2.8). */
@WebServlet("/venues")
public class VenueListServlet extends HttpServlet {

    private final VenueService venueService = new VenueService();
    private final ReservationDao reservationDao = new ReservationDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        AuthUser user = (AuthUser) req.getSession().getAttribute(AuthFilter.SESSION_USER);
        LocalDate today = AppClock.today();

        String keyword = Validator.clean(req.getParameter("keyword"), 60);
        String capText = Validator.clean(req.getParameter("minCapacity"), 6);
        String dateText = Validator.clean(req.getParameter("date"), 10);

        // Server-side validation; an invalid filter is reported and not applied
        Map<String, String> errors = new LinkedHashMap<>();
        Integer minCapacity = null;
        if (!capText.isEmpty()) {
            minCapacity = Validator.toInt(capText);
            if (minCapacity == null || minCapacity < 1) {
                errors.put("minCapacity", "Capacity must be at least 1.");
                minCapacity = null;
            }
        }
        LocalDate date = today;
        if (!dateText.isEmpty()) {
            LocalDate d = Validator.toDate(dateText);
            if (d == null || d.isBefore(today)) {
                errors.put("date", "Date cannot be in the past.");
            } else {
                date = d;
            }
        }

        try {
            List<Venue> venues = venueService.search(keyword, minCapacity, date);
            req.setAttribute("venues", venues);
            req.setAttribute("upcomingCount", reservationDao.countUpcomingForUser(user.getId(), AppClock.now()));
        } catch (SQLException e) {
            throw new ServletException("Could not load venues", e);   // shown by the 500 error page
        }

        req.setAttribute("keyword", keyword);
        req.setAttribute("minCapacity", capText);
        req.setAttribute("date", dateText.isEmpty() ? date.toString() : dateText);
        req.setAttribute("dateLabel", AppClock.day(date));
        req.setAttribute("today", today.toString());
        req.setAttribute("errors", errors);
        req.setAttribute("filtered", !keyword.isEmpty() || minCapacity != null);
        req.getRequestDispatcher("/WEB-INF/views/applicant/venues.jsp").forward(req, res);
    }
}
