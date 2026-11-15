package vrs.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import vrs.dao.ReservationDao;
import vrs.filter.AuthFilter;
import vrs.model.AuthUser;
import vrs.model.Reservation;
import vrs.util.Validator;

/**
 * GET /my-reservations?status=&q=&sort=&dir=&page=&highlight=
 * The applicant's own reservations: status pills, search, sortable columns, 10 per page (Flow 2, steps 2.26–2.28).
 */
@WebServlet("/my-reservations")
public class MyReservationsServlet extends HttpServlet {

    private static final Set<String> STATUSES = Set.of("Pending", "Approved", "Rejected", "Cancelled");
    private static final Set<String> SORTS = Set.of("id", "activity", "date", "pax", "status");

    private final ReservationDao dao = new ReservationDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        AuthUser user = (AuthUser) req.getSession().getAttribute(AuthFilter.SESSION_USER);

        // Set.of(...).contains(null) throws, so missing parameters become "" first
        String statusParam = String.valueOf(req.getParameter("status"));
        String sortParam = String.valueOf(req.getParameter("sort"));
        String status = STATUSES.contains(statusParam) ? statusParam : null;
        String q = Validator.clean(req.getParameter("q"), 60);
        String sort = SORTS.contains(sortParam) ? sortParam : "date";
        boolean asc = "asc".equals(req.getParameter("dir"));
        Integer pageParam = Validator.toInt(req.getParameter("page"));
        int page = pageParam == null || pageParam < 1 ? 1 : pageParam;

        try {
            ReservationDao.UserQuery query = new ReservationDao.UserQuery(user.getId(), status, q, sort, asc, page);
            int total = dao.countForUser(query);
            int pages = Math.max(1, (int) Math.ceil(total / (double) ReservationDao.PAGE_SIZE));
            if (page > pages) {
                page = pages;
                query = new ReservationDao.UserQuery(user.getId(), status, q, sort, asc, page);
            }
            List<Reservation> rows = dao.findPageForUser(query);

            req.setAttribute("rows", rows);
            req.setAttribute("counts", dao.statusCountsForUser(user.getId()));
            req.setAttribute("total", total);
            req.setAttribute("page", page);
            req.setAttribute("pages", pages);
            req.setAttribute("from", total == 0 ? 0 : (page - 1) * ReservationDao.PAGE_SIZE + 1);
            req.setAttribute("to", Math.min(page * ReservationDao.PAGE_SIZE, total));
        } catch (SQLException e) {
            throw new ServletException("Could not load your reservations", e);
        }
        req.setAttribute("status", status == null ? "" : status);
        req.setAttribute("q", q);
        req.setAttribute("sort", sort);
        req.setAttribute("dir", asc ? "asc" : "desc");
        req.setAttribute("highlight", Validator.toInt(req.getParameter("highlight")));
        java.util.Map<String, String> keep = new java.util.LinkedHashMap<>();   // filters kept by sort links
        if (status != null) keep.put("status", status);
        if (!q.isEmpty()) keep.put("q", q);
        req.setAttribute("keepParams", keep);
        req.getRequestDispatcher("/WEB-INF/views/applicant/my_reservations.jsp").forward(req, res);
    }
}
