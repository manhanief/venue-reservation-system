# Setup Guide: run the Venue Reservation System on your own laptop

This guide is for beginners. Follow the steps **in order**. Each step says what to do on **Windows** and on **macOS**.
Plan about **1 to 2 hours** the first time (most of it is downloading and installing).

You will install:

| Tool | Why you need it |
|---|---|
| **Java JDK** (17 or newer) | The system is written in Java |
| **Maven** | Builds the project into one file (`vrs.war`) |
| **Apache Tomcat 10.1** | The web server that runs the system |
| **Oracle Database Free** | Stores users, venues and bookings |
| **SQL Developer** (or the SQL Developer extension in VS Code) | Lets you run the database scripts |
| **Git** (optional) | Downloads the project from GitHub |
| **VS Code** (optional) | To read and edit the code |

> **Internet:** the pages load Bootstrap, icons and a font from the internet (CDN). Without internet the system still
> works, but the pages look plain and unstyled.

## Contents

1. [Get the project](#step-1-get-the-project)
2. [Install Java, Maven and Tomcat](#step-2-install-java-maven-and-tomcat)
3. [Install Oracle Database](#step-3-install-oracle-database)
4. [Create the database tables and data](#step-4-create-the-database-tables-and-data)
5. [Check the database settings in the app](#step-5-check-the-database-settings-in-the-app)
6. [Build and run the system](#step-6-build-and-run-the-system)
7. [Log in and try it](#step-7-log-in-and-try-it)
8. [Everyday use: start, stop, update, reset](#step-8-everyday-use-start-stop-update-reset)
9. [Problems and fixes](#step-9-problems-and-fixes)

---

## Step 1: Get the project

**Option A: with Git** (recommended, easy to update later)

1. Install Git: Windows: https://git-scm.com/download/win (keep the default options). macOS: open Terminal and run
   `git --version`; if it is missing, macOS offers to install it.
2. Open a terminal (Windows: **PowerShell**; macOS: **Terminal**) and run:

   ```bash
   git clone https://github.com/manhanief/venue-reservation-system.git
   cd venue-reservation-system
   ```

   The repository is private: GitHub asks you to sign in, and the owner must first add you as a collaborator
   (GitHub → repository → **Settings → Collaborators → Add people**).

**Option B: without Git**

On the GitHub page press **Code → Download ZIP**, then unzip it, for example to `C:\projects\venue-reservation-system`
(Windows) or `~/Projects/venue-reservation-system` (macOS).

> Tip: avoid folders that sync to the cloud (OneDrive, iCloud Desktop/Documents). Syncing can lock files while the
> project builds and cause strange "Could not copy" errors.

---

## Step 2: Install Java, Maven and Tomcat

### Windows

**2.1 Java (JDK 21)**

1. Go to https://adoptium.net and download **Temurin 21 (LTS)** for Windows x64 (`.msi`).
2. Run the installer. On the "Custom Setup" page, turn **on** both:
   - *Add to PATH*
   - *Set JAVA_HOME variable*
3. Open a **new** PowerShell window and check:

   ```powershell
   java -version
   ```

   You should see `openjdk version "21..."`.

**2.2 Maven**

1. Go to https://maven.apache.org/download.cgi and download the **Binary zip archive** (`apache-maven-3.x.x-bin.zip`).
2. Unzip it to `C:\tools\` and rename the folder to `C:\tools\maven` (so `C:\tools\maven\bin\mvn.cmd` exists).
3. Add Maven to the PATH:
   - Press the Windows key, type **environment variables**, open *Edit the system environment variables*.
   - Click **Environment Variables...** → under *User variables* select **Path** → **Edit** → **New** →
     type `C:\tools\maven\bin` → **OK** on every window.
4. Open a **new** PowerShell window and check:

   ```powershell
   mvn -v
   ```

   You should see `Apache Maven 3.x.x` and your Java version.

**2.3 Tomcat 10.1**

1. Go to https://tomcat.apache.org/download-10.cgi and, under *Binary Distributions → Core*, download the
   **64-bit Windows zip**. (Use **10.1**, not 9 and not 11: the project needs Jakarta Servlet 6.)
2. Unzip it to `C:\tools\` and rename the folder to `C:\tools\tomcat`
   (so `C:\tools\tomcat\bin\startup.bat` exists).

### macOS

Install Homebrew first if you do not have it (https://brew.sh), then in Terminal:

```bash
brew install openjdk maven tomcat@10
```

Check:

```bash
java -version
```

```bash
mvn -v
```

Homebrew puts Tomcat in `/opt/homebrew/opt/tomcat@10/libexec` (Apple Silicon) or `/usr/local/opt/tomcat@10/libexec`
(Intel Mac).

---

## Step 3: Install Oracle Database

You need an Oracle database that the system can reach at `localhost`, port `1521`. Pick **one** option.

### Option A (Windows, easiest): install Oracle Database Free directly, no Docker

1. Go to https://www.oracle.com/database/free/get-started/ and download **Oracle Database Free for Windows**
   (23ai, or the newer version the page offers). You may need a free Oracle account.
2. Unzip it and run **setup.exe**. Keep the default options.
3. When asked, **set a password** for the database administrator (SYSTEM). Write it down; you need it in step 4.
4. Wait until the installer finishes (it can take 10 to 20 minutes). The database starts by itself with Windows.
5. At the end, the installer shows the connection details. The pluggable database is called **FREEPDB1**.

> Older laptops: Oracle needs about 2 GB of RAM and 10 GB of disk space.
> If your laptop already has **Oracle 21c XE**, you can use it: its database is called **XEPDB1** instead of FREEPDB1
> (see step 5).

### Option B (macOS, or Windows with Docker Desktop): run Oracle in Docker

1. Install Docker Desktop from https://www.docker.com/products/docker-desktop and start it.
   In Docker Desktop → Settings → Resources, give it at least **4 GB** of memory.
2. In a terminal, run (one line; choose your own password instead of `YourSystemPassword1`):

   ```bash
   docker run -d --name vrs-oracle-dev -p 1521:1521 -e ORACLE_PWD=YourSystemPassword1 container-registry.oracle.com/database/free:latest
   ```

3. The first start takes a few minutes. Check until the status says **healthy**:

   ```bash
   docker ps
   ```

4. The SYSTEM password is the one you put after `ORACLE_PWD=`. The database is called **FREEPDB1**.

Later, start and stop it with `docker start vrs-oracle-dev` and `docker stop vrs-oracle-dev`.

### Install SQL Developer (to run the scripts)

Choose one:

- **SQL Developer** desktop app: https://www.oracle.com/database/sqldeveloper/technologies/download/
  (Windows: pick the version *with JDK included*, unzip, run `sqldeveloper.exe`; macOS: download the Mac version).
- **VS Code** with the extension **SQL Developer for VS Code** (by Oracle). Search "SQL Developer" in the Extensions view.

---

## Step 4: Create the database tables and data

You will make two connections and run three scripts from the `csc584_database` folder.

### 4.1 Connect as SYSTEM

In SQL Developer click the green **+** (New Connection) and fill in:

| Field | Value |
|---|---|
| Name | `SYSTEM` |
| Username | `system` |
| Password | the SYSTEM password from step 3 |
| Hostname | `localhost` |
| Port | `1521` |
| Service name (not SID) | `FREEPDB1` (or `XEPDB1` for 21c XE) |

Click **Test** (it should say *Success*), then **Connect**.

### 4.2 Create the VRS user

1. **File → Open** → `csc584_database/create_user.sql`.
2. (Optional) change the password `ChangeMe_Vrs1` inside the file. If you change it, remember it for step 5.
3. Make sure the **SYSTEM** connection is selected (top right of the editor), then press **F5** (*Run Script*).
4. The output should say `User VRS created.` and `Grant succeeded.`

### 4.3 Connect as VRS and create the tables

1. Make a second connection: Name `VRS`, Username `vrs`, Password `ChangeMe_Vrs1` (or your own), same hostname,
   port and service name. **Test**, then **Connect**.
2. Open `csc584_database/schema.sql`, select the **VRS** connection, press **F5**. This creates 6 tables.
3. Open `csc584_database/seed.sql`, select the **VRS** connection, press **F5**. This adds the dummy data.

### 4.4 Check

In the VRS connection run (Ctrl+Enter / Cmd+Enter):

```sql
SELECT status, COUNT(*) FROM reservations GROUP BY status;
```

You should see Approved 8, Cancelled 3, Rejected 2.

---

## Step 5: Check the database settings in the app

Open `vrs-app/src/main/resources/db.properties` in any text editor:

```properties
db.url=jdbc:oracle:thin:@//localhost:1521/FREEPDB1
db.user=vrs
db.password=ChangeMe_Vrs1
```

Change it only if your setup is different:

- Oracle 21c XE: change `FREEPDB1` to `XEPDB1`.
- You changed the VRS password in step 4.2: put the same password here.

---

## Step 6: Build and run the system

### 6.1 Build (Windows and macOS)

Open a terminal in the project folder, go into `vrs-app` and build:

```bash
cd vrs-app
```

```bash
mvn package
```

The first build downloads libraries and takes a few minutes. It ends with **BUILD SUCCESS** and creates
`vrs-app/target/vrs.war`.

### 6.2 Run on Windows (Tomcat from step 2.3)

In PowerShell, still inside `vrs-app`:

```powershell
Copy-Item target\vrs.war C:\tools\tomcat\webapps\
```

```powershell
C:\tools\tomcat\bin\startup.bat
```

A new black Tomcat window opens: keep it open while you use the system. Wait about 10 seconds, then open
**http://localhost:8080/vrs/** in your browser.

To stop the system: run `C:\tools\tomcat\bin\shutdown.bat` (or close the Tomcat window).

### 6.3 Run on macOS (one command)

Inside `vrs-app`:

```bash
./run-local.sh
```

It builds, starts a private Tomcat and prints the address: **http://localhost:8088/vrs/**
(port 8088 so it does not clash with other projects on 8080). Stop it with `./run-local.sh stop`.

If it says "permission denied", run `chmod +x run-local.sh` once.

### 6.4 Run from VS Code instead (Windows or macOS, optional)

1. Open the `vrs-app` folder in VS Code and install the recommended extensions when asked
   (*Extension Pack for Java*, *Community Server Connectors*).
2. In the **Servers** view: *Create New Server* → *No, use server on disk* → choose your Tomcat folder.
3. Build with `mvn package` (step 6.1).
4. Right-click the Tomcat server → *Add Deployment* → choose `target/vrs.war` → *Start Server*.
5. Open http://localhost:8080/vrs/

---

## Step 7: Log in and try it

All test passwords are `Password123!`

| Email | Role | What to try |
|---|---|---|
| `aina@student.example.edu.my` | Applicant | Find a venue, check a time, book it, cancel a booking |
| `huda.admin@staff.example.edu.my` | Administrator | See and cancel bookings, book for a user, manage venues, users and reports |
| `siti@student.example.edu.my` | Applicant (inactive) | Shows the "account is inactive" message: this is on purpose |

A short demo that works on any date:

1. As **Aina**: Venues → pick **Lecture Hall A** → choose a date next week, 10:00–12:00, 50 attendees →
   **Check availability** → it is free → continue, write a purpose of at least 3 letters and **Book now**.
   It appears as **Approved** in My Reservations straight away.
2. Check the same venue and time again: the system now shows a **clash** and suggests free times.
3. Log out, log in as the **admin**: **Bookings** shows Aina's new booking. Click **Book for a user**, choose
   **Daniel Lim**, the same venue and time → the form lists Aina's booking and asks for a reason →
   **Cancel 1 booking and book**.
4. Log in as **Aina** again: her booking is **Cancelled** and the Notes column says "Cancelled by administrator" with
   the reason. (The admin can also cancel a booking directly from the **Bookings** page.)
5. As the **admin**: **Venues & Blocked Periods → Blocked periods → Add** a block on that venue and time: it is refused,
   because it overlaps Daniel's approved booking.

> The dummy bookings are dated **November–December 2027**, so they are still upcoming when you run the demo.
> The Report page starts with this month and next; set **From 1 Nov 2027 – To 31 Dec 2027** to see them all.

---

## Step 8: Everyday use: start, stop, update, reset

**Start (each time you want to use it)**

1. Make sure the database is running (Windows Option A: it starts with Windows; Docker: `docker start vrs-oracle-dev`).
2. Start the system: Windows `C:\tools\tomcat\bin\startup.bat`; macOS `./run-local.sh` inside `vrs-app`.

**After you change the code** (or after `git pull` brings new changes)

- Windows: `mvn package`, copy `target\vrs.war` into `C:\tools\tomcat\webapps\` again. Tomcat reloads it by itself
  after a few seconds (if not, run `shutdown.bat` then `startup.bat`).
- macOS: run `./run-local.sh` again. No need to stop first.
- You will be logged out after an update: that is normal.

**Get the latest version from GitHub**

```bash
git pull
```

**Reset the dummy data** (undo everything you clicked during testing)

Run `schema.sql`, then `seed.sql` again as VRS (step 4.3).

**Run the unit tests**

```bash
mvn test
```

---

## Step 9: Problems and fixes

| What you see | Why | Fix |
|---|---|---|
| `java` / `mvn` *is not recognized* (Windows) | Not on the PATH, or the terminal was opened before installing | Close and reopen PowerShell. Check step 2.1 (Add to PATH) and step 2.2 |
| `JAVA_HOME is not defined` when starting Tomcat | Java installed without *Set JAVA_HOME* | Re-run the Temurin installer and turn on *Set JAVA_HOME*, or add a user variable `JAVA_HOME` = your JDK folder |
| Tomcat window opens and closes at once | Port 8080 is used by another program, or `JAVA_HOME` is missing | Open `C:\tools\tomcat\logs\catalina.*.log`. To change the port, edit `C:\tools\tomcat\conf\server.xml`: change `port="8080"` to `port="8090"` and use http://localhost:8090/vrs/ |
| `HTTP Status 404` at `/vrs/` | The war is not deployed yet, or has another name | Wait 10 seconds; check that `webapps\vrs.war` exists and a `webapps\vrs` folder appears |
| Login page says "Sorry, we cannot log you in right now" | The app cannot reach the database | Check the database is running and `db.properties` (step 5) |
| `ORA-12514` / *listener does not currently know of service* | Wrong service name | Use `FREEPDB1` (23ai Free) or `XEPDB1` (21c XE) in SQL Developer and `db.properties` |
| `ORA-12541` / *no listener* / *connection refused* | Database not started | Windows: open *Services* and start the `OracleOraDB23Home1TNSListener` and `OracleServiceFREE` services (names can differ slightly); Docker: `docker start vrs-oracle-dev` |
| `ORA-01017: invalid username/password` | Wrong password | Use the password you set in step 3 (SYSTEM) or step 4.2 (VRS) |
| `ORA-01920: user name 'VRS' conflicts` when running `create_user.sql` | The VRS user already exists | Nothing to do: skip to step 4.3 |
| "Email or password is not right" for the test accounts | `seed.sql` was not run, or ran as the wrong user | Run `schema.sql` then `seed.sql` while connected as **VRS** |
| `Could not copy webapp sources` during the build | Another build or a cloud-sync tool used the folder at the same time | Wait a few seconds and build again; keep the project outside OneDrive/iCloud |
| Pages have no colours or icons | No internet (the styles come from a CDN) | Connect to the internet and refresh |
| Old design after an update | The browser kept an old file | Press **Ctrl+Shift+R** (Windows) or **Cmd+Shift+R** (macOS) |

Still stuck? Read `vrs-app/README.md` (technical details) and `csc584_database/NOTES.md` (database rules and data),
or ask the group member who set up the repository.
