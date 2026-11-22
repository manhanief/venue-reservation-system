package vrs.service;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import vrs.dao.VenueAdminDao;
import vrs.model.Venue;
import vrs.util.Validator;

/** Add / edit / deactivate venues (Flow 3b, steps 3b.3–3b.11). */
public class VenueAdminService {

    private static final Pattern CODE = Pattern.compile("^[A-Z0-9-]{2,20}$");
    private final VenueAdminDao dao = new VenueAdminDao();

    /** The raw form values (kept so the modal can be shown again exactly as typed). */
    public record Form(String venueId, String code, String name, String location, String capacity,
                       String facilities, String description, boolean active) {
        public String getVenueId() { return venueId; }
        public String getCode() { return code; }
        public String getName() { return name; }
        public String getLocation() { return location; }
        public String getCapacity() { return capacity; }
        public String getFacilities() { return facilities; }
        public String getDescription() { return description; }
        public boolean isActive() { return active; }
        public boolean isEdit() { return venueId != null && !venueId.isBlank(); }
    }

    /**
     * Validates and saves. Returns the saved venue code.
     * @throws BookingException with field errors (e.g. code already exists, capacity must be greater than 0)
     */
    public String save(Form f) throws BookingException, SQLException {
        Map<String, String> errors = new LinkedHashMap<>();
        String code = f.code() == null ? "" : f.code().trim().toUpperCase();
        if (!CODE.matcher(code).matches()) {
            errors.put("code", "Use 2 to 20 letters, numbers or hyphens, e.g. BS-201.");
        }
        if (Validator.isBlank(f.name()) || f.name().trim().length() > 100) {
            errors.put("name", "Venue name is required (up to 100 characters).");
        }
        if (Validator.isBlank(f.location()) || f.location().trim().length() > 150) {
            errors.put("location", "Location is required (up to 150 characters).");
        }
        Integer cap = Validator.toInt(f.capacity());
        if (cap == null || cap <= 0 || cap > 5000) {
            errors.put("capacity", "Capacity must be greater than 0 (up to 5000).");
        }
        if (f.facilities() != null && f.facilities().trim().length() > 255) {
            errors.put("facilities", "Facilities must be 255 characters or fewer.");
        }
        if (f.description() != null && f.description().trim().length() > 500) {
            errors.put("description", "Description must be 500 characters or fewer.");
        }
        Long id = f.isEdit() ? Long.valueOf(Validator.toInt(f.venueId()) == null ? -1 : Validator.toInt(f.venueId())) : null;
        if (!errors.containsKey("code") && dao.codeTaken(code, id)) {
            errors.put("code", "Venue code already exists. Choose a different code.");
        }
        if (!errors.isEmpty()) {
            throw new BookingException(errors.containsKey("code") && errors.get("code").startsWith("Venue code already exists")
                    ? "Not saved yet. The venue code " + code + " is already used, so please choose another one."
                    : "The venue was not saved. Please correct the highlighted fields.", errors);
        }

        Venue v = new Venue();
        v.setCode(code);
        v.setName(f.name().trim());
        v.setLocation(f.location().trim());
        v.setCapacity(cap);
        v.setFacilities(Validator.isBlank(f.facilities()) ? null : f.facilities().trim());
        v.setDescription(Validator.isBlank(f.description()) ? null : f.description().trim());
        v.setActive(f.active());
        try {
            if (id != null) {
                v.setId(id);
                if (!dao.update(v)) {
                    throw new BookingException("Sorry, we could not find this venue. It may have been removed.");
                }
            } else {
                dao.insert(v);
            }
        } catch (SQLIntegrityConstraintViolationException dup) {
            // UNIQUE(venue_code) caught a duplicate saved by someone else a moment ago (ORA-00001)
            throw new BookingException("Not saved yet. The venue code " + code + " is already used, so please choose another one.",
                    Map.of("code", "Venue code already exists. Choose a different code."));
        }
        return code;
    }

    /** Soft delete or reactivate. */
    public void setActive(long venueId, boolean active) throws BookingException, SQLException {
        if (!dao.setActive(venueId, active)) {
            throw new BookingException("Sorry, we could not find this venue. It may have been removed.");
        }
    }
}
