# Venue Reservation System (VRS)

A web system for booking campus venues (lecture halls, seminar rooms, labs and halls).
Applicants search venues, check availability and book a free time, which is **approved at once**. Administrators see
every booking, can cancel one with a reason (or book over it for a more important event), manage venues, block times
for exams or maintenance, manage user accounts and print reports.

CSC584 Enterprise Programming group project. **All people, emails and phone numbers in this project are dummy data.**

![Find a venue](ui-mockups/screenshots/5.2a_venues.png)

> **New here? Start with the [Setup Guide](SETUP_GUIDE.md).** It explains, step by step, how to install everything
> and run the system on **Windows** or **macOS**, even if you have never used Java, Tomcat or Oracle before.

---

## What it does

| For applicants (students and staff) | For administrators |
|---|---|
| Search active venues by keyword, size and date | Dashboard with upcoming bookings, latest bookings and blocks |
| See a venue's schedule and check if a time is free | See all upcoming bookings; cancel one with a reason the applicant sees |
| Book a free time: it is **Approved at once** (purpose of at least 3 letters) | Book for an applicant; if the time is taken, cancel the clashing bookings in the same step |
| Follow every booking; see "Cancelled by administrator" and the reason | Add, edit and deactivate venues; block times (exams, maintenance) |
| Cancel your own upcoming bookings, with a reason | Create user accounts, change roles, reset passwords |
| | Report with filters, sorting, paging and print / save as PDF |

**Main rule:** two bookings clash when `new.start < existing.end AND new.end > existing.start`.
Only **Approved** bookings and **blocked periods** take a slot. The check runs again with the venue row locked when
booking, so two people can never get the same time.

## Technology

| Part | Used |
|---|---|
| Language | Java 17 or newer |
| Web | Jakarta Servlets 6, JSP + JSTL 3, Bootstrap 5.3 |
| Server | Apache Tomcat 10.1 |
| Database | Oracle Database (23ai Free / 21c XE), JDBC driver `ojdbc11`, connection pool `ucp11` (Oracle UCP) |
| Build | Maven |
| Design | MVC: Browser → Filter → Servlet → Service → DAO → Oracle |

Security features include BCrypt passwords, CSRF tokens on every form, session timeout (15 minutes),
role checks on every page, `PreparedStatement` for every query and escaped output.
The full list is in [vrs-app/README.md](vrs-app/README.md).

## Folders

| Folder | What is inside |
|---|---|
| [`vrs-app/`](vrs-app/) | The web application (Java source, JSP pages, CSS/JS, Maven `pom.xml`) |
| [`csc584_database/`](csc584_database/) | Oracle scripts: `create_user.sql`, `schema.sql` (6 tables), `seed.sql` (dummy data) and notes |
| [`csc584_flow_usecase/`](csc584_flow_usecase/) | Flowcharts and the use case diagram (PNG and SVG) |
| [`ui-mockups/`](ui-mockups/) | Clickable HTML mockups of every screen and 40 screenshots. Open `ui-mockups/index.html` in a browser |
| [`SETUP_GUIDE.md`](SETUP_GUIDE.md) | Beginner guide to install and run everything |

## Quick start (if you already have Java, Maven, Tomcat 10.1 and Oracle)

1. Run the three database scripts in `csc584_database/` (see [Setup Guide, step 4](SETUP_GUIDE.md#step-4-create-the-database-tables-and-data)).
2. Check the database settings in `vrs-app/src/main/resources/db.properties`.
3. Build: `cd vrs-app` then `mvn package`.
4. Copy `vrs-app/target/vrs.war` into Tomcat's `webapps` folder and start Tomcat.
5. Open http://localhost:8080/vrs/

On macOS with Homebrew you can run `./run-local.sh` inside `vrs-app/` instead (it uses http://localhost:8088/vrs/).

## Test accounts (dummy)

All passwords are `Password123!`

| Email | Role |
|---|---|
| `aina@student.example.edu.my` | Applicant |
| `huda.admin@staff.example.edu.my` | Administrator |
| `siti@student.example.edu.my` | Applicant, **inactive** (cannot log in, on purpose) |

## Screenshots

| | |
|---|---|
| ![Login](ui-mockups/screenshots/5.1_login.png) | ![Venue detail](ui-mockups/screenshots/5.2b_venue_detail_conflict.png) |
| ![My Reservations](ui-mockups/screenshots/5.4_my_reservations.png) | ![Admin dashboard](ui-mockups/screenshots/5.5a_admin_dashboard.png) |
| ![Bookings](ui-mockups/screenshots/5.5b_admin_bookings.png) | ![Book for a user](ui-mockups/screenshots/5.5d_admin_book_for_user_clash.png) |
| ![Report](ui-mockups/screenshots/5.5c_admin_reports.png) | |

More screenshots, including phone sizes, are in [`ui-mockups/screenshots/`](ui-mockups/screenshots/).
