package vrs.util;

import jakarta.servlet.http.HttpServletRequest;
import java.sql.SQLException;
import vrs.dao.ReservationDao;

/** Puts the Pending count for the admin navbar badge ("Requests 4") on the request. */
public final class AdminNav {

    private AdminNav() {
    }

    public static void put(HttpServletRequest req) throws SQLException {
        req.setAttribute("navPending", new ReservationDao().countByStatus("Pending"));
    }
}
