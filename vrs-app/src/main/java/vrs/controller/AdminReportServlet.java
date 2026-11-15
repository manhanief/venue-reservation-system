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
import java.util.Set;
import vrs.dao.ReportDao;
import vrs.dao.VenueAdminDao;
import vrs.model.Reservation;
import vrs.util.AdminNav;
import vrs.util.AppClock;
import vrs.util.Validator;

/**
 * GET /admin/reports?venueId=&status=&from=&to=&q=&sort=&dir=&page=&print=1  (Flow 3d)
 * Filters, summary chips, sortable columns, 10 rows per page. print=1 shows every filtered row
 * in a print layout and opens the browser print dialog ("Save as PDF").
 */
@WebServlet("/admin/reports")
public class AdminReportServlet extends HttpServlet {

    private static final Set<String> STATUSES = Set.of("Pending", "Approved", "Rejected", "Cancelled");
    private static final Set<String> SORTS = Set.of("id", "date", "venue", "activity", "applicant", "pax", "hours", "status");

    private final ReportDao reportDao = new ReportDao();
    private final VenueAdminDao venueDao = new VenueAdminDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        LocalDate today = AppClock.today();
        LocalDate defFrom = today.withDayOfMonth(1);
        LocalDate defTo = defFrom.plusMonths(2).minusDays(1);   // this month and next month

        String venueText = Validator.clean(req.getParameter("venueId"), 10);
        String statusParam = String.valueOf(req.getParameter("status"));
        String fromText = Validator.clean(req.getParameter("from"), 10);
        String toText = Validator.clean(req.getParameter("to"), 10);
        String q = Validator.clean(req.getParameter("q"), 60);
        String sortParam = String.valueOf(req.getParameter("sort"));
        String sort = SORTS.contains(sortParam) ? sortParam : "date";
        boolean asc = !"desc".equals(req.getParameter("dir"));
        boolean print = "1".equals(req.getParameter("print"));
        Integer pageParam = Validator.toInt(req.getParameter("page"));
        int page = pageParam == null || pageParam < 1 ? 1 : pageParam;

        Integer venueId = Validator.toInt(venueText);
        String status = STATUSES.contains(statusParam) ? statusParam : null;
        LocalDate from = fromText.isEmpty() ? defFrom : Validator.toDate(fromText);
        LocalDate to = toText.isEmpty() ? defTo : Validator.toDate(toText);

        Map<String, String> errors = new LinkedHashMap<>();
        if (from == null) errors.put("from", "Enter a valid date.");
        if (to == null) errors.put("to", "Enter a valid date.");
        if (from != null && to != null && to.isBefore(from)) errors.put("to", "\"To\" date must be on or after the \"From\" date.");

        try {
            AdminNav.put(req);
            req.setAttribute("venueOptions", venueDao.findAll(null, "code", true, AppClock.now()));
            if (errors.isEmpty()) {
                ReportDao.Filter f = new ReportDao.Filter(venueId == null ? null : venueId.longValue(), status, from, to, q);
                double[] sum = reportDao.summary(f);
                int total = (int) sum[0];
                int pages = Math.max(1, (int) Math.ceil(total / (double) ReportDao.PAGE_SIZE));
                page = Math.min(page, pages);
                List<Reservation> rows = reportDao.rows(f, sort, asc, print ? 0 : page);
                req.setAttribute("rows", rows);
                req.setAttribute("total", total);
                req.setAttribute("approved", (int) sum[1]);
                req.setAttribute("hours", AdminDashboardServlet.formatHours(sum[2]));
                req.setAttribute("pages", pages);
                req.setAttribute("rangeFrom", total == 0 ? 0 : (page - 1) * ReportDao.PAGE_SIZE + 1);
                req.setAttribute("rangeTo", Math.min(page * ReportDao.PAGE_SIZE, total));
                req.setAttribute("filterLabel", (venueId == null ? "All venues" : "Venue " + venueText) + ", "
                        + (status == null ? "all statuses" : status) + ", " + AppClock.day(from) + " – " + AppClock.day(to)
                        + (q.isEmpty() ? "" : ", “" + q + "”"));
            }
        } catch (SQLException e) {
            throw new ServletException("Could not build the report", e);
        }

        Map<String, String> keep = new LinkedHashMap<>();
        if (venueId != null) keep.put("venueId", venueText);
        if (status != null) keep.put("status", status);
        keep.put("from", fromText.isEmpty() ? defFrom.toString() : fromText);
        keep.put("to", toText.isEmpty() ? defTo.toString() : toText);
        if (!q.isEmpty()) keep.put("q", q);

        req.setAttribute("errors", errors);
        req.setAttribute("venueId", venueText);
        req.setAttribute("status", status == null ? "" : status);
        req.setAttribute("from", keep.get("from"));
        req.setAttribute("to", keep.get("to"));
        req.setAttribute("q", q);
        req.setAttribute("sort", sort);
        req.setAttribute("dir", asc ? "asc" : "desc");
        req.setAttribute("page", page);
        req.setAttribute("print", print);
        req.setAttribute("keepParams", keep);
        req.setAttribute("generated", AppClock.day(today) + ", " + AppClock.time(AppClock.now()));
        req.getRequestDispatcher("/WEB-INF/views/admin/report.jsp").forward(req, res);
    }
}
