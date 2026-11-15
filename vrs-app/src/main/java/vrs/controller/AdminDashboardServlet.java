package vrs.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import vrs.dao.AdminDao;
import vrs.model.Reservation;
import vrs.util.AdminNav;
import vrs.util.AppClock;

/** GET /admin/dashboard: KPI cards, latest pending requests, upcoming blocked periods (Flow 3, steps 3.2–3.3). */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private final AdminDao dao = new AdminDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LocalDateTime now = AppClock.now();
        LocalDate firstOfMonth = now.toLocalDate().withDayOfMonth(1);
        try {
            AdminNav.put(req);
            List<Reservation> pending = dao.findPending(null);
            double[] approved = dao.approvedCountAndHours(firstOfMonth.atStartOfDay(), firstOfMonth.plusMonths(1).atStartOfDay());
            int[] venues = dao.venueCounts();

            req.setAttribute("pendingCount", pending.size());
            req.setAttribute("pendingConflicts", pending.stream().filter(Reservation::isConflict).count());
            req.setAttribute("approvedMonth", (int) approved[0]);
            req.setAttribute("approvedHours", formatHours(approved[1]));
            req.setAttribute("monthLabel", firstOfMonth.getMonth().getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.ENGLISH)
                    + " " + firstOfMonth.getYear());
            req.setAttribute("activeVenues", venues[0]);
            req.setAttribute("totalVenues", venues[1]);
            req.setAttribute("inactiveCodes", String.join(", ", dao.inactiveVenueCodes()));
            req.setAttribute("blockedCount", dao.countUpcomingBlocked(now));
            req.setAttribute("blocked", dao.findUpcomingBlocked(now, 5));
            req.setAttribute("latest", dao.findLatestPending(5));
            req.setAttribute("thisWeek", dao.findApprovedBetween(now, now.plusDays(7)));
            req.setAttribute("todayLabel", now.toLocalDate().getDayOfWeek().getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.ENGLISH)
                    + ", " + now.getDayOfMonth() + " " + firstOfMonth.getMonth().getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.ENGLISH)
                    + " " + now.getYear());
        } catch (SQLException e) {
            throw new ServletException("Could not load the dashboard", e);
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, res);
    }

    static String formatHours(double h) {
        return h == Math.floor(h) ? String.valueOf((long) h) : String.valueOf(Math.round(h * 10) / 10.0);
    }
}
