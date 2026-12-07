# VRS flowcharts and use case model: notes

| File | What it is |
|---|---|
| `png/flow_1_auth.png` | Flow 1: login, session, role-based routing, 403, logout |
| `png/flow_2_applicant.png` | Flow 2: applicant search → availability → book (Approved at once) → My Reservations → cancel |
| `png/flow_3_admin.png` | Flow 3: administrator, one swimlane per module (bookings, venues, blocked periods, report, users) |
| `png/use_case.png` | Use case diagram (2 actors, 17 use cases) |
| `svg/*.svg` | Same diagrams as editable vector files (open in a browser, Inkscape, or import into draw.io) |
| `src/build_diagrams.py` | Generates the SVGs (Python 3, standard library only) |
| `src/export_png.sh` | Runs the generator, then exports 2x PNGs with headless Google Chrome |

To change a diagram: edit the node/edge lists in `src/build_diagrams.py`, then run `./src/export_png.sh` in this folder.

**Shapes used (standard flowchart notation):** terminator (Start/End), process (rectangle), input/output (parallelogram,
used for screens and forms), decision (diamond, every exit labelled Yes/No or with the option name), on-page connector
(circle with a letter). Red rectangles are error or feedback paths. Each shape has a step number (for example `2.13`)
so the UI notes and the proposal text can point to an exact step.

Data used in the examples comes from `../csc584_database/seed.sql`. All demo bookings and blocked periods are in
Nov–Dec 2027, so they are still upcoming when you run the demo.

**Booking rule:** a booking is **Approved at once** when the time is free. There is no Pending status and no
approval step. An administrator can cancel an Approved booking with a reason, or book for an applicant (and, if the
time is taken, cancel the clashing bookings in the same step).

---

## Flow 1: Login, session and role-based routing

| Step | Description |
|---|---|
| 1.1–1.2 | User opens VRS. If a valid session already exists, jump to role routing (connector **B**). |
| 1.3–1.4 | Single Login page for both roles: email and password. |
| 1.5–1.6 | Client-side check (HTML5 `required`/`type=email` + JS regex). Failure shows inline errors without sending the form. |
| 1.7–1.9 | `POST /login`: CSRF token and server-side validation. Invalid input re-displays the form with field errors. |
| 1.10–1.11 | Email not found or BCrypt hash does not match → generic alert **"Email or password is not right"** (does not reveal which one was wrong). |
| 1.12–1.13 | `account_status = 'Inactive'` → alert "Your account is inactive. Please ask the VRS administrator to reactivate it." Example: Siti Mariam (user 7). |
| 1.14 | New session ID (prevents session fixation), store user and role, 15-minute idle timeout. |
| 1.15–1.17 | Route by role: Applicant → Venues page; Administrator → Admin Dashboard. |
| 1.18–1.20 | Every protected request passes the AuthFilter. Expired session → back to Login with "Your session ended" (connector **A**). |
| 1.21–1.22 | Wrong role for the URL (e.g. applicant opens `/admin/*`) → 403 "No access to this page". |
| 1.23 | Request handled by Servlet → Service → DAO. |
| 1.24–1.26 | Log out invalidates the session and clears the cookie, then shows "You are logged out". |

## Flow 2: Applicant

**Part 1: search and check availability**

| Step | Description |
|---|---|
| 2.1–2.2 | Applicant home is the Venues page: keyword, minimum capacity, date filters. |
| 2.3–2.4 | Invalid filters (capacity < 1, past date) → inline errors; back to the form. |
| 2.5–2.7 | Only **active** venues are queried (OC-01 never appears). No results → empty state with "Clear filters" (connector **A**). |
| 2.8–2.9 | Venue cards → "Check availability" loads the venue and the schedule for the chosen date: approved bookings and blocked periods. |
| 2.10–2.12 | Availability form: date, start, end, expected attendees. Rules: start in the future, end after start, attendees ≤ capacity. |
| 2.13–2.14 | Overlap with an **Approved** booking or a blocked period → CONFLICT result showing the clashing slot and "Try another time" (connector **B**). Example: DK-A01, 19 Nov 2027 15:00–18:00 clashes with #10 (14:00–17:00). Cancelled and Rejected rows do not block. |
| 2.15 | AVAILABLE → "Continue to booking" (connector **C** to Part 2). |

**Part 2: book, track and cancel**

| Step | Description |
|---|---|
| 2.16–2.19 | Booking form (activity name, purpose of **at least 3 letters**, max 500 characters) → Review → "Book now" opens a confirm modal; Cancel closes it and returns to editing. |
| 2.20–2.22 | Server re-validates everything and re-runs the overlap check with the venue row locked (someone else may have booked the time meanwhile). Failure → form shown again with a server error alert (connector **D**). |
| 2.23–2.25 | INSERT with `status = 'Approved'` inside the same transaction, so two people can never get the same time. Database error → ROLLBACK and a friendly "Please try again" alert. |
| 2.26–2.27 | Redirect to My Reservations with a "Booking #id is confirmed!" toast. List has status filter pills, search and a Notes column ("Cancelled by administrator: reason" or "Booked for you by an administrator"). |
| 2.28–2.30 | Cancel is allowed only for the applicant's **own, upcoming, Approved** booking. Otherwise the button is disabled and the server also refuses (connector **E**). Example: Aina can cancel #1, #2, #5, #6 but not #3 (Rejected) or #4 (Cancelled). |
| 2.31–2.33 | Cancel modal requires a reason; empty reason keeps the modal open with "Reason is required". |
| 2.34–2.37 | UPDATE to Cancelled with `cancel_reason` and `cancelled_at` in a transaction; ROLLBACK on error; success toast and refreshed list. |

## Flow 3: Administrator

| Step | Description |
|---|---|
| 3.1–3.3 | Admin Dashboard (KPI cards: Upcoming bookings 8, Approved this month, Active venues 5, Upcoming blocked periods 3; latest bookings; upcoming blocked periods; "Book for a user" button), then choose a module. Every lane returns through connector **D**. Logout follows Flow 1 (1.24–1.26). |

**(a) Bookings (approved at once)**

| Step | Description |
|---|---|
| 3a.1–3a.2 | Bookings page: upcoming Approved bookings, soonest first, with search. Choose Cancel on a row, or "Book for a user". |
| 3a.3–3a.5 | Cancel modal: a reason for the applicant is required (5–255 characters); otherwise the modal stays open with the error. |
| 3a.6–3a.8 | Transaction: lock the venue row, then the booking row (`SELECT ... FOR UPDATE`). If it is no longer Approved and upcoming (already cancelled or started) → ROLLBACK and an error toast. |
| 3a.9 | `status = 'Cancelled'`, `cancel_reason`, `cancelled_at`; INSERT a `Cancelled` row into `reservation_actions`; COMMIT. The time is free at once. |
| 3a.10–3a.12 | Book for a user form: active applicant, active venue, date/time, attendees, activity, purpose (≥ 3 letters). Invalid input → form shown again with inline errors. |
| 3a.13–3a.15 | Transaction: lock the venue row and look for clashes. A **blocked period** is never overridden → ROLLBACK, "change or delete that blocked period first". |
| 3a.16–3a.18 | Clash with **Approved** bookings → the form lists them and asks for one reason; the button becomes "Cancel N booking(s) and book". If the reason is missing or the clashing bookings changed meanwhile, the list is shown again. Example: DK-A01, 24 Nov 2027 17:00–20:00 clashes with #13. |
| 3a.19–3a.20 | Each clashing booking is Cancelled with that reason (+ `Cancelled` action); the new booking is inserted as Approved (+ `Booked` action); one COMMIT, so it is all or nothing. Seed example: #7 was cancelled to make room for #13. |
| 3a.21 | Toast and refreshed list. The applicant sees "Cancelled by administrator" and the reason (or "Booked for you by an administrator") in My Reservations. |

**(b) Venues**

| Step | Description |
|---|---|
| 3b.1–3b.2 | Venues tab with Active/Inactive badges; choose Add/Edit or Deactivate. |
| 3b.3–3b.5 | Add/Edit modal (Edit is pre-filled). Required fields; capacity must be > 0; inline errors keep the modal open. |
| 3b.6–3b.7 | `venue_code` must be unique → "Venue code already exists" (e.g. entering `BS-201`). |
| 3b.8 | INSERT or UPDATE with PreparedStatement. |
| 3b.9–3b.11 | Deactivate confirm modal (Bootstrap modal, not `confirm()`); No returns to the table; Yes sets `is_active = 0` (soft delete). |
| 3b.12 | Success toast and refreshed table. |

**(c) Blocked periods**

| Step | Description |
|---|---|
| 3c.1–3c.2 | Blocked periods tab; choose Add/Edit or Delete. |
| 3c.3–3c.5 | Modal: venue, start, end, reason. End must be after start; reason required. |
| 3c.6–3c.7 | Must not overlap an **Approved** reservation → error naming the booking, nothing saved. Example: DK-A01, 24 Nov 2027 13:00–15:00 overlaps #1. |
| 3c.8 | INSERT or UPDATE. |
| 3c.9–3c.11 | Delete confirm modal; No returns to the table; Yes deletes the row (blocked periods are the only hard delete). |
| 3c.12 | Success toast and refreshed table. |

**(d) Report**

| Step | Description |
|---|---|
| 3d.1–3d.3 | Filters: venue, status, date range, keyword. "From" must not be after "To". |
| 3d.4–3d.5 | Query with PreparedStatement, ORDER BY the chosen column, `OFFSET n ROWS FETCH NEXT 10 ROWS ONLY` (Oracle). Summary chips + sortable, paginated table. The default range is this month and next; for the demo data choose 1 Nov – 31 Dec 2027 (total 13, approved 8, booked hours 21). |
| 3d.6 | Sort, page or search again → re-query. |
| 3d.7 | Print view using print CSS; the browser's "Save as PDF" gives a PDF (no server-side PDF/CSV export). |

**(e) Users: there is no self-registration; only administrators create accounts**

| Step | Description |
|---|---|
| 3e.1–3e.2 | Users table with role and Active/Inactive badges; choose Add/Edit, or Reset password / Deactivate. |
| 3e.3–3e.5 | Add/Edit modal: full name, email, phone, role, Active. Adding also sets a first password (8–72 characters with a letter and a number, entered twice). Invalid input keeps the modal open with inline errors. |
| 3e.6–3e.7 | Email must be unique (any letter case) → "already registered". An administrator cannot remove their own admin role or deactivate themself. |
| 3e.8 | INSERT (password stored as a BCrypt hash) or UPDATE the account. |
| 3e.9–3e.11 | Reset password (same password rule, BCrypt) or Deactivate confirm (not allowed on your own account) → UPDATE `password_hash` or `account_status`. |
| 3e.12 | Success toast. A deactivated user, or one whose role changed, is logged out at their next click (the AuthFilter re-checks the account on every request). |

---

## Use case model

**Actors:** Applicant (student or staff), Administrator.

| Use case | Actor | Relationship | Flow steps |
|---|---|---|---|
| Log in | Both | | 1.3–1.17 |
| Log out | Both | | 1.24–1.26 |
| Browse / search active venues | Applicant | | 2.2–2.8 |
| View venue details & schedule | Applicant | | 2.9 |
| Check availability | Applicant | «include» Detect conflicts | 2.10–2.15 |
| Book a venue (approved at once) | Applicant | «include» Check availability, «include» Detect conflicts | 2.16–2.26 |
| View my reservations | Applicant | | 2.27 |
| Cancel reservation | Applicant | «extend» View my reservations | 2.28–2.37 |
| View dashboard | Administrator | | 3.2 |
| View upcoming bookings | Administrator | | 3a.1–3a.2 |
| Cancel booking (reason required) | Administrator | «extend» View upcoming bookings, «extend» Book for a user (when the time is taken) | 3a.3–3a.9, 3a.19 |
| Book for a user | Administrator | «include» Detect conflicts | 3a.10–3a.21 |
| Manage venues (add, edit, deactivate) | Administrator | | 3b.1–3b.12 |
| Manage blocked periods | Administrator | «include» Detect conflicts | 3c.1–3c.12 |
| Manage users (add, role, reset password, deactivate) | Administrator | | 3e.1–3e.12 |
| View / print report | Administrator | | 3d.1–3d.7 |
| Detect conflicts (overlap rule) | (included) | | 2.13, 2.20, 3a.13–3a.16, 3c.6 |

Every use case appears in at least one flowchart, and every flowchart path belongs to a use case.

## Planned screens per flow (for the UI mockup stage)

| Screen | Flow steps |
|---|---|
| login.html | 1.3–1.13, 1.20, 1.26 |
| venues.html | 2.2–2.8 |
| venue_detail.html | 2.9–2.15 |
| reservation_form.html | 2.16–2.25 |
| my_reservations.html | 2.26–2.37 |
| admin_dashboard.html | 3.2–3.3 |
| admin_bookings.html | 3a.1–3a.9, 3a.21 |
| admin_book_for_user.html | 3a.10–3a.20 |
| admin_venues.html | 3b.1–3b.12, 3c.1–3c.12 |
| admin_reports.html | 3d.1–3d.7 |
| admin_users.html | 3e.1–3e.12 |
