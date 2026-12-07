# VRS web application (Venue Reservation System)

Java 17+, Jakarta Servlets 6 + JSP/JSTL 3, JDBC (Oracle), Bootstrap 5.3, Apache Tomcat 10.1.
MVC: Browser → Filter → Servlet (controller) → Service → DAO → Oracle.

The screens follow the approved mockups in `../ui-mockups/` and the flowcharts in `../csc584_flow_usecase/`.
The database scripts are in `../csc584_database/`.

## Build stages

| Stage | Contents | Status |
|---|---|---|
| 1 | Project setup, login/logout, sessions, role filter, CSRF, error pages, applicant **Venues** page, admin dashboard placeholder | **Done** |
| 2 | Venue detail + availability check, 3-step booking form, My Reservations + cancel | **Done** |
| 3 | Admin dashboard, Bookings (cancel with a reason), Book for a user (replace clashing bookings in one transaction) | **Done** |
| 4 | Admin venues + blocked periods CRUD, report (filters, sort, 10-row pages, print) | **Done** |
| 5 | Admin **Users** page: add accounts (no self-registration), edit role, reset password, deactivate | **Done** |
| 6 | Friendlier UI redesign (look and feel, phone cards); no change to behaviour. See section 4 | **Done** |
| 7 | **Auto-approve:** bookings are Approved at once (no Pending, no approval step); admin cancel with reason; admin "Book for a user"; Purpose needs 3 letters | **Done** |

All screens from the mockups are built.

**Assumption to confirm with your group:** bookings must fall between **08:00 and 22:00** (the range of the day timeline).
Change `OPEN_HOUR` / `CLOSE_HOUR` in `model/TimelineItem.java` if your campus uses different hours.

## 1. Prepare the Oracle database (once)

Use any Oracle 19c / 21c XE / 23ai Free. In SQL Developer or SQL*Plus:

1. As **SYSTEM**, connected to the pluggable database (`FREEPDB1` on 23ai Free, `XEPDB1` on 21c XE), run
   `../csc584_database/create_user.sql` (change the password inside first).
2. As **VRS**, run `../csc584_database/schema.sql`, then `../csc584_database/seed.sql`.

Then point the app at it: edit `src/main/resources/db.properties`, or set environment variables
`VRS_DB_URL`, `VRS_DB_USER`, `VRS_DB_PASSWORD` (these win over the file).

```properties
db.url=jdbc:oracle:thin:@//localhost:1521/FREEPDB1
db.user=vrs
db.password=ChangeMe_Vrs1
```

## 2. Run it

New to Java, Tomcat or Oracle? Follow the step-by-step [Setup Guide](../SETUP_GUIDE.md) (Windows and macOS).

### In VS Code (Windows or macOS)

1. Install a JDK 17 or newer, and Apache Tomcat **10.1** (unzip it anywhere).
2. Open this `vrs-app` folder. Accept the recommended extensions
   (Extension Pack for Java, Community Server Connectors, Oracle SQL Developer).
3. In the **Servers** view: *Create New Server* → *No, use server on disk* → choose the Tomcat 10.1 folder.
4. Build the WAR: Maven view → `vrs-app` → Lifecycle → `package` (or `mvn package` in a terminal).
5. Right-click the Tomcat server → *Add Deployment* → `target/vrs.war` → *Start Server*.
6. Open http://localhost:8080/vrs/

### From a terminal (macOS / Linux)

```bash
./run-local.sh
```

Builds the WAR and runs it in a private Tomcat on http://localhost:8088/vrs/ (stop with `./run-local.sh stop`).

### Test accounts (all dummy, password `Password123!`)

| Email | Role | Notes |
|---|---|---|
| `aina@student.example.edu.my` | Applicant | Home page: Venues |
| `huda.admin@staff.example.edu.my` | Administrator | Home page: Admin dashboard |
| `siti@student.example.edu.my` | Applicant | **Inactive**, cannot log in |

## 3. Project layout

```text
src/main/java/vrs/
  controller/   Servlets (one per page/action): Login, Logout, VenueList, VenueDetail, ReservationForm,
                MyReservations, CancelReservation, AdminDashboard, AdminBookings, AdminBookForUser, AdminVenues,
                AdminReport, AdminUsers
  service/      Business rules: AuthService (BCrypt login), VenueService, AvailabilityService (check +
                suggestions), ReservationService (book / cancel in transactions), SlotRequest (validation),
                AdminBookingService (admin cancel / book for a user in transactions), VenueAdminService,
                BlockedPeriodService (overlap check after locking the venue), UserAdminService
  dao/          JDBC with PreparedStatement only: UserDao, VenueDao, ScheduleDao, ReservationDao, AdminDao,
                VenueAdminDao, BlockedPeriodDao, ReportDao, UserAdminDao
  model/        User, AuthUser (session), Venue, BusySlot (+ the overlap rule), Reservation, TimelineItem, BlockedPeriod
  filter/       SecurityHeadersFilter -> AuthFilter -> CsrfFilter (order set in web.xml)
  util/         ConnectionFactory (Oracle UCP pool), Validator, Flash (toast after redirect), AppClock, AppLifecycle
src/main/webapp/
  WEB-INF/views/   JSP pages (not reachable directly, only through servlets)
  WEB-INF/jspf/    shared fragments: head, navbars (public/applicant/admin), footer, csrf field
  assets/          app.css (same as the mockups), app.js (validation, toasts, sorting)
src/test/java/     JUnit 5 tests (mvn test)
```

## 4. Look and feel

The UI was redesigned in Nov 2026 to be friendlier, without changing any servlet, service, DAO, URL or form field:

| What | Details |
|---|---|
| Style | Light surfaces, one brand blue, rounded corners, soft shadows, *Plus Jakarta Sans* (Google Fonts, system-font fallback). All colours are tokens in `:root` of `assets/app.css` |
| Navbar | White and sticky; active page is a soft blue pill; name + role + Log out on the right |
| Status badges | Soft tints with dark text and an icon (Approved green, Cancelled grey, Rejected red for old history; the Pending style is kept for old rows); Active/Inactive and role badges match |
| Applicant home | "How booking works" (3 steps) above the filters; venue cards say **Check availability** |
| Phones (< 768 px) | Every table (`vrs-table table-stack`) becomes stacked cards using `data-label` on each cell; sortable columns become "Sort by" chips; dashboard KPI cards two per row |
| Pop-up messages | White toast with coloured edge, icon, bold first sentence + detail, close button and progress bar; closes by itself (success/info 5 s, errors 8 s), hover/focus pauses it. All messages use plain, friendly words (first sentence = what happened, then what to do) |
| Caching | `head.jspf` links `app.css?v=N` (and `footer.jspf` `app.js?v=N`); raise `N` after changing the stylesheet so browsers fetch the new file |
| Encoding | `web.xml` `<jsp-config>` reads every JSP/JSPF as UTF-8 (fixed "Â·" in the cancel modal and "â€”" for an empty phone) |

The mockups in `../ui-mockups/` use the same `app.css` (keep the two files identical).

## 5. Security and quality features

| Feature | Where |
|---|---|
| BCrypt passwords; same message for unknown email and wrong password | `AuthService` |
| Inactive accounts refused (checked after the password) | `AuthService` |
| New session ID at login (no session fixation), 15-minute timeout | `LoginServlet`, `web.xml` |
| Login required everywhere; `/admin/*` admin only; applicant pages applicant only (403) | `AuthFilter` |
| CSRF token on every POST form (including login and logout) | `CsrfFilter`, `jspf/csrf.jspf` |
| Session cookie `HttpOnly` + `SameSite=Strict`; cookie cleared at logout | `web.xml`, `META-INF/context.xml`, `LogoutServlet` |
| `X-Frame-Options`, `nosniff`, no caching of private pages | `SecurityHeadersFilter` |
| Two-layer validation: browser (HTML5 + regex) and server (`Validator`) with inline messages | login, venues |
| All output escaped with `<c:out>`; LIKE wildcards escaped in search | JSPs, `VenueDao` |
| Friendly 403 / 404 / 500 pages; no stack traces shown | `web.xml`, `views/error/` |
| Overlap rule `start < other.end AND end > other.start`; only Approved bookings and blocked periods block | `ScheduleDao`, `BusySlot` |
| Booking re-checks everything in one transaction after `SELECT ... FOR UPDATE` on the venue row, then inserts it as **Approved** | `ReservationService.submit` |
| Purpose: at least 3 letters, max 500 characters (browser `data-min-letters` + server) | `ReservationService.validateDetails`, `app.js` |
| Cancel: own + upcoming + Approved only, reason required, row locked first | `ReservationService.cancel` |
| Database errors roll back and show a friendly message ("Sorry, something went wrong on our side. Nothing was changed…") | `ReservationService`, servlets |
| Post/Redirect/Get with one-time success/error toasts | `Flash`, `jspf/footer.jspf` |
| Server-side search, sort (whitelisted columns), 10-row pages with `OFFSET ... FETCH` | `ReservationDao` |
| Admin cancel: reason required (5–255, shown to the applicant); one transaction locks the venue row, then the booking row (same order as booking, so no deadlock); only upcoming Approved bookings; logs a `Cancelled` action | `AdminBookingService.cancel`, `AdminBookingsServlet` |
| Book for a user: active applicant only (not an admin), active venue; a blocked period is never overridden; clashing Approved bookings are listed and cancelled with one reason in the **same transaction** as the new booking (all or nothing); if the clashes changed meanwhile, the list is shown again | `AdminBookingService.bookForUser`, `AdminBookForUserServlet` |
| The applicant sees "Cancelled by administrator" + the reason, or "Booked for you by an administrator" | `reservation_actions`, `my_reservations.jsp` |
| Venue code unique (checked first, and `UNIQUE` / ORA-00001 caught if two saves race); capacity > 0 | `VenueAdminService` |
| Deactivate = soft delete: hidden from search, detail page 404, cannot be booked (also not by an admin); reservations kept for reports | `VenueAdminDao`, `AdminBookingService` |
| Blocked period cannot overlap an Approved reservation; checked after locking the venue row (same lock as booking) | `BlockedPeriodService` |
| Form errors in a modal: the page comes back with the modal open, values kept, messages under the fields | `AdminVenuesServlet`, `venues.jsp` |
| Report: filters, summary (total, approved, approved hours), whitelisted sort, 10-row pages; print view with all rows | `ReportDao`, `AdminReportServlet` |
| No self-registration: only administrators create accounts; email unique (any case); password rule 8–72 with a letter and a number; BCrypt | `UserAdminService` |
| An administrator cannot remove their own admin role or deactivate themself | `UserAdminService` |
| A deactivated user, or one whose role changed, is logged out at their next request | `AuthFilter` |

## 6. Tests

- `mvn test`: unit tests for the overlap rule, email/number/date validation, initials and the 3-letter Purpose rule (8 tests).
- Auto-approve (7 Dec 2026, seed data moved to Nov–Dec 2027): 42 end-to-end checks passed (booking is Approved at once,
  clash refused, 3-letter Purpose in both forms, admin cancel needs a reason / cannot cancel twice / needs CSRF, admin
  booking with and without a clash, stale clash list refused, inactive applicant / admin / inactive venue refused,
  blocked period never overridden, applicant sees "Cancelled by administrator", every page loads).
  The checks below were run on the earlier Pending/approve flow (Stages 1–6).
- End-to-end HTTP checks against Oracle 23ai Free on 15 Nov 2026 (database reset to the seed data afterwards):
  - Stage 1: 28 passed (login cases, role rules, CSRF, session fixation, filters, escaping, headers, logout, error pages).
  - Stage 2: 32 passed (schedule, conflict with approved booking and with blocked period, suggestions, every validation
    rule, inactive venue 404, 3-step form, server-side errors, submit = Pending, re-check when the slot was taken
    meanwhile, list filters/search/sort/pages, every cancel rule, other applicant's reservation refused, admin 403).
  - Stage 3: 22 passed (dashboard KPIs and lists, request order, conflict detail, approve refused on overlap even when
    the disabled button is bypassed, reject needs remarks, approve/reject saved with the decision row, decided twice,
    cancelled meanwhile, block added meanwhile, start already passed, CSRF and role checks, the applicant sees the
    remarks, and **two administrators approving overlapping requests at the same moment: exactly one is approved**).
  - Stage 4: 34 passed (venue list sort/search, capacity 0 and duplicate code refused with the modal reopened, add/edit,
    HTML escaped, deactivate hides the venue from applicants and blocks approval, reactivate, blocked period overlap /
    order / past / reason rules, add-edit-delete, applicant sees a new block at once, CSRF and role checks, report
    totals, pages, filters, sorting that keeps filters, bad input ignored, date-range error, print view).
  - Users: 24 passed (list, filters, duplicate email any case, weak / mismatched password, invalid email, add with BCrypt,
    new user can log in, role change and deactivation end the old session at the next click, reset password, reactivate,
    cannot demote or deactivate yourself, CSRF and role checks, no public registration page).
  - Plus a headless-browser check that Edit / Add / Deactivate / Delete buttons fill their modals correctly.
- UI redesign (18 Nov 2026): every applicant and admin page, the error page and the modals checked in a browser at 1440 px
  and 375 px (no sideways page scroll, every table fits at 1440 px, stacked cards on phones); `mvn test` passed.
- Pop-up messages (20 Nov 2026): a real error toast from the server (cancelling Rejected #3 is refused, no data changed),
  timing measured in the browser (success 5.2 s, error 8.2 s, 2 s pause gives 7.2 s), desktop and 375 px layout; `mvn test` passed.
