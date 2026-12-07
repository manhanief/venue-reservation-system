package vrs.model;

import java.util.ArrayList;
import java.util.List;

/** A row of the VENUES table. */
public class Venue {

    private long id;
    private String code;
    private String name;
    private String location;
    private int capacity;
    private String facilities;
    private String description;
    private boolean active;

    /** Upcoming Approved bookings of this venue (admin venue list). */
    private int upcomingBookings;

    public int getUpcomingBookings() { return upcomingBookings; }
    public void setUpcomingBookings(int upcomingBookings) { this.upcomingBookings = upcomingBookings; }

    /** JSON used by the Edit button to pre-fill the venue modal (all values escaped by vrs.util.Json). */
    public String getEditJson() {
        return vrs.util.Json.object(
                "venueId", String.valueOf(id), "code", code, "name", name, "location", location,
                "capacity", String.valueOf(capacity), "facilities", facilities, "description", description,
                "active", String.valueOf(active));
    }

    /** JSON for the Deactivate confirm modal. */
    public String getDeactivateJson() {
        return vrs.util.Json.object("venueId", String.valueOf(id), "text:vname", name, "text:vcode", code,
                "text:vbookings", String.valueOf(upcomingBookings));
    }

    /** Approved bookings and blocked periods on the date being viewed (filled by the service). */
    private List<BusySlot> busySlots = new ArrayList<>();

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public String getFacilities() { return facilities; }
    public void setFacilities(String facilities) { this.facilities = facilities; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public List<BusySlot> getBusySlots() { return busySlots; }
    public void setBusySlots(List<BusySlot> busySlots) { this.busySlots = busySlots; }

    /** Facilities as a list, split on commas. */
    public List<String> getFacilityList() {
        List<String> out = new ArrayList<>();
        if (facilities != null) {
            for (String f : facilities.split(",")) {
                if (!f.isBlank()) {
                    out.add(f.trim());
                }
            }
        }
        return out;
    }

    /** Bootstrap Icons name for the venue card (chosen from the code prefix). */
    public String getIcon() {
        String c = code == null ? "" : code.toUpperCase();
        if (c.startsWith("LAB")) return "bi-pc-display";
        if (c.startsWith("DK")) return "bi-person-video3";
        if (c.startsWith("MR")) return "bi-briefcase";
        if (c.startsWith("MPH")) return "bi-bank";
        if (c.startsWith("BS")) return "bi-people";
        return "bi-building";
    }
}
