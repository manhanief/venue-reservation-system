package vrs.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import vrs.dao.ScheduleDao;
import vrs.dao.VenueDao;
import vrs.model.BusySlot;
import vrs.model.Venue;

/** Venue search for applicants (Flow 2, steps 2.5–2.8). */
public class VenueService {

    private final VenueDao venueDao = new VenueDao();
    private final ScheduleDao scheduleDao = new ScheduleDao();

    /** Active venues matching the filters, each with its busy slots on the chosen date. */
    public List<Venue> search(String keyword, Integer minCapacity, LocalDate date) throws SQLException {
        List<Venue> venues = venueDao.searchActive(keyword, minCapacity);
        Map<Long, List<BusySlot>> busy = scheduleDao.findBusyOnDate(date).stream()
                .collect(Collectors.groupingBy(BusySlot::getVenueId));
        for (Venue v : venues) {
            v.setBusySlots(busy.getOrDefault(v.getId(), List.of()));
        }
        return venues;
    }
}
