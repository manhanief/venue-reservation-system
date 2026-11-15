package vrs.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import vrs.dao.AdminDao;
import vrs.dao.ScheduleDao;
import vrs.filter.AuthFilter;
import vrs.model.AuthUser;
import vrs.model.BusySlot;
import vrs.model.Reservation;
import vrs.model.TimelineItem;
import vrs.service.BookingException;
import vrs.service.RequestReviewService;
import vrs.util.AdminNav;
import vrs.util.AppClock;
import vrs.util.Flash;
import vrs.util.Validator;

/**
 * /admin/requests : pending list + detail panel with the automatic conflict check (Flow 3a).
 *   GET  ?id=&q=                      show the list and one request
 *   POST action=approve|reject        decide (CSRF-protected), then back to the list (Post/Redirect/Get)
 */
@WebServlet("/admin/requests")
public class AdminRequestsServlet extends HttpServlet {

    private static final Logger LOG = Logger.getLogger(AdminRequestsServlet.class.getName());

    private final AdminDao adminDao = new AdminDao();
    private final ScheduleDao scheduleDao = new ScheduleDao();
    private final RequestReviewService review = new RequestReviewService();

    /** One line of the automatic check list. */
    public record Check(boolean ok, String text) {
        public boolean isOk() { return ok; }
        public String getText() { return text; }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        show(req, res, Validator.toInt(req.getParameter("id")), null, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        AuthUser admin = (AuthUser) req.getSession().getAttribute(AuthFilter.SESSION_USER);
        Integer id = Validator.toInt(req.getParameter("reservationId"));
        String action = req.getParameter("action");
        String remarks = Validator.clean(req.getParameter("remarks"), 255);
        try {
            if (id == null) {
                throw new BookingException("Request not found.");
            }
            if ("approve".equals(action)) {
                Reservation r = review.approve(admin.getId(), id, remarks);
                Flash.success(req, "Request #" + id + " approved. " + r.getActivityName() + " is now booked.");
            } else if ("reject".equals(action)) {
                review.reject(admin.getId(), id, remarks);
                Flash.success(req, "Request #" + id + " rejected. Your remarks were sent to the applicant.");
            } else {
                throw new BookingException("Unknown action.");
            }
            res.sendRedirect(req.getContextPath() + "/admin/requests");
        } catch (BookingException e) {
            if ("reject".equals(action) && id != null && e.getMessage().startsWith("Remarks are required")) {
                // Show the same request again with the Reject modal open and the message under the field
                show(req, res, id, e.getMessage(), remarks);
                return;
            }
            Flash.error(req, e.getMessage());
            res.sendRedirect(req.getContextPath() + "/admin/requests" + (id == null ? "" : "?id=" + id));
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Decision on request " + id + " failed", e);
            Flash.error(req, "The decision could not be saved because of a system problem. Nothing was changed. Please try again.");
            res.sendRedirect(req.getContextPath() + "/admin/requests" + (id == null ? "" : "?id=" + id));
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse res, Integer selectedId, String rejectError, String rejectRemarks)
            throws ServletException, IOException {
        String q = Validator.clean(req.getParameter("q"), 60);
        try {
            AdminNav.put(req);
            List<Reservation> pending = adminDao.findPending(q);
            Reservation sel = null;
            if (selectedId != null) {
                sel = pending.stream().filter(r -> r.getId() == selectedId).findFirst().orElse(null);
            }
            if (sel == null && !pending.isEmpty()) {
                sel = pending.get(0);
            }
            if (sel != null) {
                fillChecks(req, sel);
            }
            req.setAttribute("pending", pending);
            req.setAttribute("sel", sel);
            req.setAttribute("q", q);
            req.setAttribute("rejectError", rejectError);
            req.setAttribute("rejectRemarks", rejectRemarks);
        } catch (SQLException e) {
            throw new ServletException("Could not load pending requests", e);
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/requests.jsp").forward(req, res);
    }

    /** The automatic conflict check shown in the detail panel (same rules as the approval transaction). */
    private void fillChecks(HttpServletRequest req, Reservation r) throws SQLException {
        List<BusySlot> clashes = scheduleDao.findBusyForVenueDetailed(r.getVenueId(), r.getStart(), r.getEnd());
        BusySlot booked = clashes.stream().filter(b -> !b.isBlocked()).findFirst().orElse(null);
        BusySlot blocked = clashes.stream().filter(BusySlot::isBlocked).findFirst().orElse(null);
        boolean future = r.getStart().isAfter(AppClock.now());
        boolean capacity = r.getExpectedAttendees() <= r.getVenueCapacity();

        List<Check> checks = new ArrayList<>();
        checks.add(new Check(r.isVenueActive(), r.isVenueActive() ? "Venue is active" : "Venue is inactive"));
        checks.add(new Check(capacity, "Attendees within capacity (" + r.getExpectedAttendees() + " ≤ " + r.getVenueCapacity() + ")"));
        checks.add(new Check(future, future ? "Start time is in the future" : "Start time has already passed"));
        checks.add(new Check(booked == null, booked == null ? "No overlap with approved bookings"
                : "Overlaps approved booking " + booked.getLabel() + " (" + booked.getTimeRange() + ")"));
        checks.add(new Check(blocked == null, blocked == null ? "No overlap with blocked periods"
                : "Overlaps blocked period \"" + blocked.getLabel() + "\" (" + blocked.getTimeRange() + ")"));

        // Timeline of that day: everything that blocks the venue, plus this request
        java.time.LocalDate day = r.getStart().toLocalDate();
        List<TimelineItem> timeline = new ArrayList<>();
        for (BusySlot b : scheduleDao.findBusyForVenueDetailed(r.getVenueId(), day.atStartOfDay(), day.plusDays(1).atStartOfDay())) {
            String label = b.isBlocked() ? "Blocked" : b.getLabel().split(" ")[0] + " booked";
            TimelineItem t = TimelineItem.of(b.getStart(), b.getEnd(), day, b.isBlocked() ? "blocked" : "booked", label);
            if (t != null) timeline.add(t);
        }
        boolean clash = booked != null || blocked != null;
        TimelineItem me = TimelineItem.of(r.getStart(), r.getEnd(), day, clash ? "request conflict" : "request", "#" + r.getId() + " request");
        if (me != null) timeline.add(me);

        req.setAttribute("checks", checks);
        req.setAttribute("clash", clash ? (booked != null ? booked : blocked) : null);
        req.setAttribute("canApprove", r.isVenueActive() && capacity && future && !clash);
        req.setAttribute("timeline", timeline);
    }
}
