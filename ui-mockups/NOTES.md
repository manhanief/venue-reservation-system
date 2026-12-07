# VRS UI mockups: notes

Static high-fidelity mockups for the Venue Reservation System (CSC584). Plain HTML + Bootstrap 5.3.3 +
Bootstrap Icons 1.11.3 (jsDelivr CDN), one shared stylesheet and one small script. No build step.

**Start here:** open `index.html` (the storyboard) in a browser. It links every screen in workflow order.

- Data is the same as `../csc584_database/seed.sql` (bookings in Nov–Dec 2027). Reference "today" is **Sunday, 14 November 2027**.
- **Booking rule:** a booking is **Approved at once** when the time is free (no Pending, no approval step). An administrator
  can cancel a booking with a reason, or book for an applicant and replace clashing bookings in the same step.
- Applicant shown: **Aina Sofea (dummy)**. Admin shown: **Nurul Huda (dummy)**. All people and emails are fake.
- Flowchart step numbers (for example `2.13`) refer to `../csc584_flow_usecase/NOTES.md`.

## Files

| Path | What it is |
|---|---|
| `index.html` | Storyboard: all screens in workflow order with thumbnails, one-line descriptions, flow steps and state links |
| `login.html` | 5.1 Login |
| `venues.html` | 5.2a Venues (applicant home) |
| `venue_detail.html` | 5.2b Venue detail + check availability |
| `reservation_form.html` | 5.3 Booking form |
| `my_reservations.html` | 5.4 My Reservations |
| `admin_dashboard.html` | 5.5a Admin dashboard |
| `admin_bookings.html` | 5.5b Bookings (upcoming Approved bookings, admin Cancel with a reason) |
| `admin_book_for_user.html` | 5.5d Book for a user (replace clashing bookings with one reason) |
| `admin_reports.html` | 5.5c Reservation report |
| `admin_venues.html` | 5.6 Venues & blocked periods |
| `admin_users.html` | 5.7 Users (account management by administrators; there is no self-registration) |
| `assets/app.css` | Shared styles, identical to `../vrs-app/src/main/webapp/assets/app.css`. All colours are CSS variables in `:root` (brand, neutrals, the 4 status colours, timeline colours) |
| `assets/app.js` | Demo-only behaviour: mockup states, client-side validation (including the 3-letter Purpose rule), toasts, sortable headers, character counter, password toggle |
| `screenshots/` | 45 PNGs: every screen and key state at 1440 px, five at 390 px phone width (venues, venue detail, My Reservations, report, bookings), and the storyboard |
| `tools/screenshot.mjs` | Re-creates all screenshots with the Google Chrome already installed (Node 22+, no packages) |

## Shared layout (every page)

| Part | Details | Future JSP |
|---|---|---|
| Navbar | White, stays at the top while scrolling. Brand mark (no university logo), role-based menu, active page shown as a soft blue pill (`aria-current="page"`), user name with role underneath, Log out. Collapses to a menu button below 992 px. | `/WEB-INF/jspf/navbar_applicant.jspf`, `navbar_admin.jspf`, `navbar_public.jspf` (login) |
| Applicant menu | Venues, My Reservations | |
| Admin menu | Dashboard, Bookings, Venues & Blocked Periods, Users, Reports | |
| Breadcrumbs + page title | On every page except login (a trail above the login page would have nothing to link to) | inside each view |
| Footer | Copyright line + "dummy data" note | `/WEB-INF/jspf/footer.jspf` |

Each page marks these blocks with `<!-- JSP: include ... -->` comments, and marks repeated rows with
`<!-- JSP: <c:forEach ...> -->`, so the HTML can be split into JSP views and fragments directly.

**Look and feel** (friendly redesign, Nov 2026): light surfaces, one brand blue (`--vrs-primary #2f5bd3`),
rounded corners (14 px cards, 10 px buttons and fields), soft shadows and the free *Plus Jakarta Sans* font
(Google Fonts, falls back to the system font). Buttons and form fields are larger and have a clear focus ring.

**Status badges** (one CSS class each, used on every screen): Approved = success (green), Cancelled = secondary (grey),
Rejected = danger (red, old history only), drawn as soft tints with dark text. (The Pending style stays in the stylesheet for old rows.) Each badge also has an icon,
so colour is not the only cue. Active/Inactive and role badges use the same tints.

**Pop-up messages (toasts):** a white card at the top right (full width on phones) with a coloured edge and icon
(green success, blue info, yellow warning, red error), a bold first sentence, a short friendly detail line, a close (×)
button and a thin progress bar. They close by themselves: success and info after 5 seconds, errors after 8 seconds.
Hovering or focusing the message pauses the timer. Wording style: say what happened in plain words first
("Booking #14 is confirmed!", "Sorry, that time was just taken."), then what it means or what to do next.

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
| Filter bar | Keyword, minimum capacity, date (defaults to Fri 19 Nov 2027), Search + Clear |
| Validation | Capacity must be at least 1, date cannot be in the past (state `invalid`) |
| Result summary | "5 active venues · availability shown for Fri, 19 Nov 2027"; inactive venues are not listed |
| "How booking works" | Three steps above the filters: Find a venue → Check availability → Book it (approved at once if free) (compact row on phones) |
| Venue cards | Name, code, location, capacity, facilities, that day's busy times, "Check availability". No tags |
| Empty state | "No venues match your filters" + Clear filters (state `empty`) |
| Header shortcut | My Reservations button with "3 upcoming" badge |

### 5.2b Venue detail + availability: `venue_detail.html`
**Flow 2, steps 2.9–2.15** · Next: Reservation form

| Component | Notes |
|---|---|
| Venue information | Description, code, location, capacity, facilities, Active badge |
| Day schedule | Timeline 08:00–22:00 + list: blocked 08:00–13:00 (Faculty examination), approved 14:00–17:00. Note: any other time between 08:00 and 22:00 is free to book |
| Check availability form | Date, start, end, expected attendees (max = capacity) |
| CONFLICT result (default) | 15:00–18:00 overlaps the approved booking; the requested time is drawn in red under the timeline; three free 3-hour slots as buttons; "Try another time" |
| AVAILABLE result | 17:00–20:00 for 120 people + "Continue to booking" (state `available`) |
| Validation | End after start, attendees ≤ 200 (state `invalid`) |

### 5.3 Booking form: `reservation_form.html`
**Flow 2, steps 2.16–2.25** · Next: My Reservations (with success toast)

| Component | Notes |
|---|---|
| 3-step indicator | Choose slot ✓ → Details → Review |
| "Your slot" summary | Venue, date, time (3 hours), attendees 120 / 200, "Change" link back to 5.2b |
| Details form | Activity name (5–150 chars), purpose (**at least 3 letters**, max 500 chars) with a live "M / 500" counter |
| Server-side error | Error summary alert + field message "Purpose needs at least 3 letters (you entered 2)" (state `servererror`) |
| Approved note | The booking is Approved at once; an administrator may still cancel it for an important event, with a reason |
| Review step | Read-only summary + "Edit details" (state `review`) |
| Confirm modal | Bootstrap modal, not `confirm()`; summary + "checked once more, then Approved at once" ("Yes, book it", state `confirm`) |

### 5.4 My Reservations: `my_reservations.html`
**Flow 2, steps 2.26–2.37** · Next: Venues (New reservation)

| Component | Notes |
|---|---|
| Status filter pills | All / Approved / Rejected / Cancelled, each with a live count (Rejected is shown only when there are such rows) |
| Search | Filters activity and venue as you type |
| Table | ID, activity, venue, date & time, attendees, status badge, notes, action. Sortable headers (ID, activity, date, attendees). Pagination footer |
| Cancel rules | Enabled only for own upcoming Approved (#1, #2, #5). Disabled rows say why: Rejected, Already cancelled, Already past, Cancelled by administrator |
| Admin cancellation | Notes show "Cancelled by administrator:" and the reason in red (state `admincancel`, #2) |
| Cancel modal | Reason is required (counter, `is-invalid` message, state `cancelerror`), "cannot be undone" warning |
| Toasts | "Booking #14 is confirmed!" + highlighted new Approved row (state `submitted`); "Reservation #2 is cancelled" (state `cancelled`) |

### 5.5a Admin dashboard: `admin_dashboard.html`
**Flow 3, steps 3.2–3.3** · Next: Bookings, Book for a user, Venues, Reports

| Component | Notes |
|---|---|
| KPI cards | Upcoming bookings 7, Approved this month 7 (18 h), Active venues 5 of 6, Upcoming blocked periods 3. Each card links to its page |
| Latest bookings | Newest 5 by booking time, with status badge and "Booked by admin" / "Cancelled by admin" notes |
| Header button | "Book for a user" (opens 5.5d) |
| Upcoming blocked periods | Date tiles + venue code + time |
| Approved bookings in the next 7 days | #2, #9 and #10 |
| Toast | "Welcome back" (state `welcome`) |

### 5.5b Bookings: `admin_bookings.html`
**Flow 3a, steps 3a.1–3a.9, 3a.21** · Next: Book for a user / applicant sees the result in 5.4

| Component | Notes |
|---|---|
| Bookings list | Upcoming Approved bookings, soonest first (7 rows), search by activity, applicant or venue code. "Booked by administrator" under #13 |
| Cancel | Opens a modal with the booking summary; the **reason is required** (5–255 chars) and is shown to the applicant (states `cancel`, `cancelerror`) |
| After cancel | Row leaves the list, toast "Booking #8 is cancelled." (state `cancelled`) |
| After Book for a user | New #14 row; with a replacement, #10 is gone and the toast says "Cancelled to make room: #10." (states `booked`, `replaced`) |

### 5.5d Book for a user: `admin_book_for_user.html`
**Flow 3a, steps 3a.10–3a.20** · Next: Bookings (with toast)

| Component | Notes |
|---|---|
| Form | Applicant (active applicants only), active venue, date, start, end, attendees, activity name, purpose (≥ 3 letters) |
| Free time (default) | DK-A01, Fri 19 Nov 2027 17:00–20:00 for Priya Nair (dummy) → "Book now" |
| Clash | 14:00–17:00 clashes with #10 AI Awareness Talk. A red box lists the booking that will be cancelled and asks for one reason; the button becomes "Cancel 1 booking and book" (state `clash`; missing reason = state `clasherror`) |
| Rules | All or nothing (one transaction). Blocked periods are never overridden. If the clashing bookings change while deciding, the list is shown again |
| Server check | Purpose under 3 letters (state `letters`) |

### 5.5c Reports: `admin_reports.html`
**Flow 3d, steps 3d.1–3d.7** · Next: print

| Component | Notes |
|---|---|
| Filters | Venue (inactive OC-01 included), status, date range, keyword; "To" must be on or after "From" (state `invalid`) |
| Summary chips | Total reservations 13, Approved 8, Total booked hours 21 h (approved only); update with the filters |
| Table | 9 columns, sortable headers with sort icons, 10 rows per page (page 2 = state `page2`) |
| Filtered example | Approved in November 2027: 7 rows, 18 h (state `filtered`, linked from the dashboard KPI) |
| Download PDF / Print | Opens the browser print dialog. Print CSS hides navigation and filters, adds a report header with the filters used, and prints every filtered row. "Save as PDF" gives a file (no server-side PDF/CSV export) |

### 5.6 Venues & blocked periods: `admin_venues.html`
**Flow 3b, steps 3b.1–3b.12 and Flow 3c, steps 3c.1–3c.12** · Next: Dashboard

| Component | Notes |
|---|---|
| Tabs | Venues (6) / Blocked periods (3); breadcrumb follows the tab |
| Venues table | Code, name, location, capacity, facilities, Active/Inactive badge, Edit + Deactivate (or Reactivate). Search, sortable, pagination footer |
| Add / Edit modal | Edit is pre-filled. Errors: "Venue code already exists" (state `venueedit`), "Capacity must be greater than 0" (state `venueadd`) |
| Deactivate modal | Soft delete explained; shows how many upcoming bookings the venue has (they stay booked; cancel them in Bookings) (state `deactivate`) |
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
| Dual-layer validation | Browser checks (HTML5 + regex + 3-letter rule, `is-invalid`) on every form; server-style errors in 5.1 (invalid / inactive), 5.3 (server error summary), 5.5d (clash, 3 letters), 5.6 (code exists, overlap) |
| Role-based navigation + active state + breadcrumbs | Applicant navbar (5.2–5.4), admin navbar (5.5–5.7), breadcrumbs on every page except login |
| Confirmation modals (no `confirm()`) | Book (5.3), cancel (5.4), admin cancel with reason (5.5b), deactivate and delete (5.6), deactivate user (5.7) |
| Success toasts | 5.4 booked / cancelled, 5.5a welcome, 5.5b cancelled / booked for a user, 5.6 saved / deactivated / deleted |
| Searchable / sortable / paginated tables | 5.4, 5.5c, 5.6, 5.7 (5.5b list is searchable) |
| Responsive layout | All pages checked at 390 px: no page-level sideways scroll; tables become stacked cards with sort chips; dashboard KPI cards two per row |
| Accessibility basics | Labels on every field, `aria-current`, `aria-live` results, status icons + text, keyboard-sortable headers, visible focus ring |

## Screenshots

`screenshots/` file names start with the proposal section (for example `5.2b_venue_detail_conflict.png`).
Phone-width examples: `phone_390_venues.png`, `phone_390_venue_detail_conflict.png`, `phone_390_my_reservations.png`,
`phone_390_admin_reports.png`, `phone_390_admin_bookings.png` (stacked table cards).

To re-create them after a change (from the project folder):

```bash
node ui-mockups/tools/screenshot.mjs
```

Add a prefix to re-shoot only some, for example `node ui-mockups/tools/screenshot.mjs 5.4`.

## Limits of the mockups

- The JavaScript only imitates the server for the demo (seed rows are written into each page). Security
  (BCrypt, CSRF, session filter) is not real here; hidden `csrfToken` fields only mark where it goes.
- Changes made by clicking (cancel, book, add venue) are not saved; reloading the page resets it.
- Time inputs show 12- or 24-hour format depending on the computer's settings.
