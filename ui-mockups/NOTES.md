# VRS UI mockups: notes

Static high-fidelity mockups for the Venue Reservation System (CSC584). Plain HTML + Bootstrap 5.3.3 +
Bootstrap Icons 1.11.3 (jsDelivr CDN), one shared stylesheet and one small script. No build step.

**Start here:** open `index.html` (the storyboard) in a browser. It links every screen in workflow order.

- Data is the same as `../csc584_database/seed.sql`. Reference "today" is **Sunday, 15 November 2026**.
- Applicant shown: **Aina Sofea (dummy)**. Admin shown: **Nurul Huda (dummy)**. All people and emails are fake.
- Flowchart step numbers (for example `2.13`) refer to `../csc584_flow_usecase/NOTES.md`.

## Files

| Path | What it is |
|---|---|
| `index.html` | Storyboard: all screens in workflow order with thumbnails, one-line descriptions, flow steps and state links |
| `login.html` | 5.1 Login |
| `venues.html` | 5.2a Venues (applicant home) |
| `venue_detail.html` | 5.2b Venue detail + check availability |
| `reservation_form.html` | 5.3 Reservation form |
| `my_reservations.html` | 5.4 My Reservations |
| `admin_dashboard.html` | 5.5a Admin dashboard |
| `admin_requests.html` | 5.5b Pending requests (approve / reject) |
| `admin_reports.html` | 5.5c Reservation report |
| `admin_venues.html` | 5.6 Venues & blocked periods |
| `admin_users.html` | 5.7 Users (account management by administrators; there is no self-registration) |
| `assets/app.css` | Shared styles, identical to `../vrs-app/src/main/webapp/assets/app.css`. All colours are CSS variables in `:root` (brand, neutrals, the 4 status colours, timeline colours) |
| `assets/app.js` | Demo-only behaviour: mockup states, client-side validation, toasts, sortable headers, character counter, password toggle |
| `screenshots/` | 40 PNGs: every screen and key state at 1440 px, four at 390 px phone width (venues, venue detail, My Reservations, report), and the storyboard |
| `tools/screenshot.mjs` | Re-creates all screenshots with the Google Chrome already installed (Node 22+, no packages) |

## Shared layout (every page)

| Part | Details | Future JSP |
|---|---|---|
| Navbar | White, stays at the top while scrolling. Brand mark (no university logo), role-based menu, active page shown as a soft blue pill (`aria-current="page"`), user name with role underneath, Log out. Collapses to a menu button below 992 px. | `/WEB-INF/jspf/navbar_applicant.jspf`, `navbar_admin.jspf`, `navbar_public.jspf` (login) |
| Applicant menu | Venues, My Reservations | |
| Admin menu | Dashboard, Requests (pending count badge), Venues & Blocked Periods, Users, Reports | |
| Breadcrumbs + page title | On every page except login (a trail above the login page would have nothing to link to) | inside each view |
| Footer | Copyright line + "dummy data" note | `/WEB-INF/jspf/footer.jspf` |

Each page marks these blocks with `<!-- JSP: include ... -->` comments, and marks repeated rows with
`<!-- JSP: <c:forEach ...> -->`, so the HTML can be split into JSP views and fragments directly.

**Look and feel** (friendly redesign, Nov 2026): light surfaces, one brand blue (`--vrs-primary #2f5bd3`),
rounded corners (14 px cards, 10 px buttons and fields), soft shadows and the free *Plus Jakarta Sans* font
(Google Fonts, falls back to the system font). Buttons and form fields are larger and have a clear focus ring.

**Status badges** (one CSS class each, used on every screen): Pending = warning (yellow), Approved = success (green),
Rejected = danger (red), Cancelled = secondary (grey), drawn as soft tints with dark text. Each badge also has an icon,
so colour is not the only cue. Active/Inactive and role badges use the same tints.

**Pop-up messages (toasts):** a white card at the top right (full width on phones) with a coloured edge and icon
(green success, blue info, yellow warning, red error), a bold first sentence, a short friendly detail line, a close (×)
button and a thin progress bar. They close by themselves: success and info after 5 seconds, errors after 8 seconds.
Hovering or focusing the message pauses the timer. Wording style: say what happened in plain words first
("Request #13 is sent!", "Sorry, that time was just taken."), then what it means or what to do next.

**Tables on phones:** below 768 px every table (classes `vrs-table table-stack`) turns into stacked cards: one card per row,
the column name on the left (`data-label` on each cell) and the value on the right, action buttons at the bottom. Sortable
columns become a row of "Sort by" chips. On larger screens the tables are unchanged.

## Mockup states

Each screen can show several states for review and screenshots:

- Use the dark **Mockup state** button (bottom left), or add `?state=<name>` to the address.
- Add `?shot=1` to hide the button and the demo-accounts box (used for screenshots).
- The demo also works by clicking: forms validate, modals open, toasts appear, tables sort and filter.
  Demo login: `aina@student.example.edu.my` (applicant), `huda.admin@staff.example.edu.my` (admin),
  `siti@student.example.edu.my` (inactive), password `Password123!`.

---

## Screen by screen

### 5.1 Login: `login.html`
**Flow 1, steps 1.3–1.13, 1.20, 1.26** · Next: Venues (applicant) or Admin dashboard (admin)

| Component | Notes |
|---|---|
| Public navbar + footer | No menu before login |
| Two-panel card | Left: what VRS does (hidden on phones). Right: the form |
| Email + password | Icons, `required`, email regex, show/hide password button |
| Inline validation | `is-invalid` + message under each field (state `client`) |
| Server alerts | "Email or password is not right" (`invalid`), "Your account is inactive" (`inactive`), "Your session ended" (`expired`), "You are logged out" (`loggedout`) |
| Note | "Inactive accounts cannot log in" + 15-minute session timeout |

### 5.2a Venues (applicant home): `venues.html`
**Flow 2, steps 2.2–2.8** · Next: Venue detail

| Component | Notes |
|---|---|
| Filter bar | Keyword, minimum capacity, date (defaults to Fri 20 Nov 2026), Search + Clear |
| Validation | Capacity must be at least 1, date cannot be in the past (state `invalid`) |
| Result summary | "5 active venues · availability shown for Fri, 20 Nov 2026"; inactive venues are not listed |
| "How booking works" | Three steps above the filters: Find a venue → Check availability → Send your request (compact row on phones) |
| Venue cards | Name, code, location, capacity, facilities, that day's busy times, "Check availability". No tags |
| Empty state | "No venues match your filters" + Clear filters (state `empty`) |
| Header shortcut | My Reservations button with "2 pending" badge |

### 5.2b Venue detail + availability: `venue_detail.html`
**Flow 2, steps 2.9–2.15** · Next: Reservation form

| Component | Notes |
|---|---|
| Venue information | Description, code, location, capacity, facilities, Active badge |
| Day schedule | Timeline 08:00–22:00 + list: blocked 08:00–13:00 (Faculty examination), approved 14:00–17:00. Note that Pending requests do not block |
| Check availability form | Date, start, end, expected attendees (max = capacity) |
| CONFLICT result (default) | 15:00–18:00 overlaps the approved booking; the requested time is drawn in red under the timeline; three free 3-hour slots as buttons; "Try another time" |
| AVAILABLE result | 17:00–20:00 for 120 people + "Continue to booking" (state `available`) |
| Validation | End after start, attendees ≤ 200 (state `invalid`) |

### 5.3 Reservation form: `reservation_form.html`
**Flow 2, steps 2.16–2.25** · Next: My Reservations (with success toast)

| Component | Notes |
|---|---|
| 3-step indicator | Choose slot ✓ → Details → Review |
| "Your slot" summary | Venue, date, time (3 hours), attendees 120 / 200, "Change" link back to 5.2b |
| Details form | Activity name (5–150 chars), purpose (20–500 chars) with live counter |
| Server-side error | Error summary alert + field message "Purpose must be at least 20 characters (you entered 13)" (state `servererror`) |
| Pending note | Status starts as PENDING and does not reserve the slot until approved |
| Review step | Read-only summary + "Edit details" (state `review`) |
| Confirm modal | Bootstrap modal, not `confirm()`; summary + Pending warning (state `confirm`) |

### 5.4 My Reservations: `my_reservations.html`
**Flow 2, steps 2.26–2.37** · Next: Venues (New reservation)

| Component | Notes |
|---|---|
| Status filter pills | All / Pending / Approved / Rejected / Cancelled, each with a live count |
| Search | Filters activity and venue as you type |
| Table | ID, activity, venue, date & time, attendees, status badge, admin remarks, action. Sortable headers (ID, activity, date, attendees). Pagination footer |
| Cancel rules | Enabled only for own upcoming Pending/Approved (#1, #2, #5). Disabled rows say why: Rejected, Already cancelled, Already past |
| Cancel modal | Reason is required (counter, `is-invalid` message, state `cancelerror`), "cannot be undone" warning |
| Toasts | "Request #13 submitted" + highlighted new row (state `submitted`); "Reservation #2 cancelled" (state `cancelled`) |

### 5.5a Admin dashboard: `admin_dashboard.html`
**Flow 3, steps 3.2–3.3** · Next: Requests, Venues, Reports

| Component | Notes |
|---|---|
| KPI cards | Pending 4 (1 conflict), Approved this month 4 (10 h), Active venues 5 of 6, Upcoming blocked periods 3. Each card links to its page |
| Latest pending requests | Table with a Clear / Conflict flag per row and a Review button that opens that request |
| Upcoming blocked periods | Date tiles + venue code + time |
| Approved bookings this week | #9 and #10 |
| Toast | "Welcome back" (state `welcome`) |

### 5.5b Requests: `admin_requests.html`
**Flow 3a, steps 3a.1–3a.12** · Next: back to Dashboard / applicant sees result in 5.4

| Component | Notes |
|---|---|
| Pending list | Oldest first, search, Clear/Conflict flag, selected item highlighted |
| Detail panel | Applicant + email, venue + location, date/time, attendees vs capacity (bar + %), purpose, submitted time |
| Automatic conflict check | Five checks (active venue, capacity, future start, no approved overlap, no blocked overlap) + timeline. #7 shows CONFLICT with #1 (default); #8 shows NO CONFLICT (state `clean`) |
| Approve | Disabled with explanation while a conflict exists. Otherwise a confirm modal with an optional remark (state `approve`) |
| Reject | Modal with **required** remarks (state `reject`, error state `rejecterror`) |
| After a decision | Request leaves the list, counts update, toast (state `approved`) |

### 5.5c Reports: `admin_reports.html`
**Flow 3d, steps 3d.1–3d.7** · Next: print

| Component | Notes |
|---|---|
| Filters | Venue (inactive OC-01 included), status, date range, keyword; "To" must be on or after "From" (state `invalid`) |
| Summary chips | Total reservations 12, Approved 4, Total booked hours 10 h (approved only); update with the filters |
| Table | 9 columns, sortable headers with sort icons, 10 rows per page (page 2 = state `page2`) |
| Filtered example | Approved in November 2026: 4 rows, 10 h (state `filtered`, linked from the dashboard KPI) |
| Download PDF / Print | Opens the browser print dialog. Print CSS hides navigation and filters, adds a report header with the filters used, and prints every filtered row. "Save as PDF" gives a file (no server-side PDF/CSV export) |

### 5.6 Venues & blocked periods: `admin_venues.html`
**Flow 3b, steps 3b.1–3b.12 and Flow 3c, steps 3c.1–3c.12** · Next: Dashboard

| Component | Notes |
|---|---|
| Tabs | Venues (6) / Blocked periods (3); breadcrumb follows the tab |
| Venues table | Code, name, location, capacity, facilities, Active/Inactive badge, Edit + Deactivate (or Reactivate). Search, sortable, pagination footer |
| Add / Edit modal | Edit is pre-filled. Errors: "Venue code already exists" (state `venueedit`), "Capacity must be greater than 0" (state `venueadd`) |
| Deactivate modal | Soft delete explained; warns about the venue's pending request (state `deactivate`) |
| Blocked periods table | Venue, from, to, reason, created by, Edit + Delete |
| Add / Edit blocked period | Venue, from, to, reason. Overlap error naming approved reservation #1 (state `blockedadd`) |
| Delete modal | Confirm with "cannot be undone" (state `blockeddelete`) |
| Toasts | After save / deactivate / delete (state `saved` shows one) |

### 5.7 Users: `admin_users.html`
**Flow 3e, steps 3e.1–3e.12** · Next: Dashboard

| Component | Notes |
|---|---|
| Users table | Name ("You" on your own row), email, phone, role badge (Administrator / Applicant), Active/Inactive badge, created date. Search, role filter, sortable headers |
| Add / Edit modal | Full name, email (unique, used to log in), phone (optional), role, Active switch. Adding also asks for a first password + confirm (8–72 characters with a letter and a number); editing hides the password fields |
| Email already registered | Error summary + field message (state `emailtaken`) |
| Reset password modal | New password + confirm; stored as a BCrypt hash (state `resetpw`) |
| Deactivate modal | Soft delete: the user cannot log in and is logged out at their next click; reactivate any time (state `deactivate`) |
| Safety rules | An administrator cannot remove their own admin role or deactivate themself (own Deactivate button disabled) |
| No registration | The login page has no sign-up link: only administrators create accounts |

---

## Where each later system-rubric item is shown

| Item | Where |
|---|---|
| Dual-layer validation | Browser checks (HTML5 + regex, `is-invalid`) on every form; server-style errors in 5.1 (invalid / inactive), 5.3 (server error summary), 5.6 (code exists, overlap) |
| Role-based navigation + active state + breadcrumbs | Applicant navbar (5.2–5.4), admin navbar (5.5–5.6), breadcrumbs on every page except login |
| Confirmation modals (no `confirm()`) | Submit (5.3), cancel (5.4), approve and reject (5.5b), deactivate and delete (5.6), deactivate user (5.7) |
| Success toasts | 5.4 submitted / cancelled, 5.5a welcome, 5.5b approved / rejected, 5.6 saved / deactivated / deleted |
| Searchable / sortable / paginated tables | 5.4, 5.5c, 5.6, 5.7 (5.5b list is searchable) |
| Responsive layout | All pages checked at 390 px: no page-level sideways scroll; tables become stacked cards with sort chips; dashboard KPI cards two per row |
| Accessibility basics | Labels on every field, `aria-current`, `aria-live` results, status icons + text, keyboard-sortable headers, visible focus ring |

## Screenshots

`screenshots/` file names start with the proposal section (for example `5.2b_venue_detail_conflict.png`).
Phone-width examples: `phone_390_venues.png`, `phone_390_venue_detail_conflict.png`, `phone_390_my_reservations.png`,
`phone_390_admin_reports.png` (stacked table cards).

To re-create them after a change (from the project folder):

```bash
node ui-mockups/tools/screenshot.mjs
```

Add a prefix to re-shoot only some, for example `node ui-mockups/tools/screenshot.mjs 5.4`.

## Limits of the mockups

- The JavaScript only imitates the server for the demo (seed rows are written into each page). Security
  (BCrypt, CSRF, session filter) is not real here; hidden `csrfToken` fields only mark where it goes.
- Changes made by clicking (approve, cancel, add venue) are not saved; reloading the page resets it.
- Time inputs show 12- or 24-hour format depending on the computer's settings.
