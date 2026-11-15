package vrs.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;
import vrs.dao.VenueDao;
import vrs.model.Venue;
import vrs.service.AvailabilityService;
import vrs.service.SlotRequest;
import vrs.util.AppClock;
import vrs.util.Validator;

/**
 * GET /venues/detail?id=&date=&start=&end=&attendees=
 * Venue information, the day schedule and the availability check (Flow 2, steps 2.9–2.15).
 * The check form uses GET, so a result can be bookmarked and the suggestion buttons are plain links.
 */
@WebServlet("/venues/detail")
public class VenueDetailServlet extends HttpServlet {

    private final VenueDao venueDao = new VenueDao();
    private final AvailabilityService availability = new AvailabilityService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Integer id = Validator.toInt(req.getParameter("id"));
        try {
            Optional<Venue> venue = id == null ? Optional.empty() : venueDao.findById(id);
            if (venue.isEmpty() || !venue.get().isActive()) {
                res.sendError(HttpServletResponse.SC_NOT_FOUND);   // inactive venues cannot be viewed or booked
                return;
            }
            Venue v = venue.get();
            LocalDate today = AppClock.today();
            String dateParam = Validator.isBlank(req.getParameter("date")) ? today.toString() : req.getParameter("date");
            SlotRequest slot = SlotRequest.of(dateParam, req.getParameter("start"), req.getParameter("end"),
                    req.getParameter("attendees"), v.getCapacity());
            boolean asked = slot.isSubmitted();

            // The schedule shows the chosen day when it is a valid, non-past date; otherwise today
            LocalDate day = slot.getDate() != null && !slot.getDate().isBefore(today) ? slot.getDate() : today;
            AvailabilityService.DayView view = availability.dayView(v.getId(), day, asked ? slot : null);

            req.setAttribute("venue", v);
            req.setAttribute("slot", slot);
            req.setAttribute("asked", asked);
            req.setAttribute("errors", asked ? slot.getErrors() : java.util.Map.of());
            req.setAttribute("view", view);
            req.setAttribute("day", day.toString());
            req.setAttribute("dayLabel", AppClock.day(day));
            req.setAttribute("today", today.toString());
            req.getRequestDispatcher("/WEB-INF/views/applicant/venue_detail.jsp").forward(req, res);
        } catch (SQLException e) {
            throw new ServletException("Could not load the venue", e);
        }
    }
}
