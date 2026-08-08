# Student Grade Tracker (Desktop Edition)

A **standalone Java desktop application** — no Tomcat, no servlets, no
browser, no application server. You run it exactly like any normal Java
program. It's a Swing GUI that talks directly to MySQL over JDBC.

## Technology Stack

| Layer | Technology |
|---|---|
| UI | Java Swing (FlatLaf modern theme) |
| Logic | Plain Java (DAO pattern) |
| Database | MySQL, accessed via JDBC |
| Charts | Hand-drawn with Java2D (bar + pie charts) — no external chart library |
| Packaging | Maven (produces one runnable jar) |

## Project Structure

```
StudentGradeTrackerDesktop/
├── pom.xml
├── database.sql
├── README.md
└── src/main/
    ├── resources/
    │   └── db.properties          <- host/port/credentials live here now
    └── java/com/sgt/
        ├── Main.java              <- entry point, run this
        ├── model/Student.java
        ├── dao/StudentDAO.java
        ├── util/DBConnection.java, GradeUtil.java
        └── gui/
            ├── LoginDialog.java
            ├── MainFrame.java
            ├── DashboardPanel.java
            ├── DashboardCallbacks.java
            ├── AddStudentPanel.java
            ├── ViewStudentsPanel.java
            ├── EditStudentDialog.java
            ├── ReportPanel.java
            ├── GraphPanel.java
            └── AboutPanel.java
```

---

## Step 1 — Set up MySQL

You still need MySQL running (this is the only "server" involved — no web
server at all).

```bash
mysql -u root -p < database.sql
```

This creates the `student_grade_tracker` database, the `students` and
`admin_users` tables, a default login, and 8 sample students.

## Step 2 — Set your DB connection (host, port, credentials)

Connection settings are no longer hard-coded in a `.java` file — they live in
`src/main/resources/db.properties`:

```properties
db.host=localhost
db.port=3306
db.name=student_grade_tracker
db.user=root
db.password=root
db.useSSL=false
db.serverTimezone=UTC
```

Edit `db.port` (and host/user/password) to match your MySQL server — common
reasons to change it: a non-default MySQL install, a Docker container mapped
to a different port, or a remote/cloud database.

**After the app is already built as a jar**, you can still change the port
without recompiling anything: drop a `db.properties` file with the same keys
into the **same folder** as `StudentGradeTracker.jar`. That external copy is
checked first and overrides the one bundled inside the jar. `DBConnection`
prints which one it picked (and the host:port it's using) to the console on
startup, which is the first place to look if a connection fails.

## Step 3 — Run it

### Option A — Straight from IntelliJ / Eclipse (easiest)

1. Open the folder as a Maven project (`File → Open`, pick this folder —
   `pom.xml` will be auto-detected).
2. Wait for Maven to download the two dependencies (`mysql-connector-j` and
   `flatlaf`) — needs an internet connection the first time.
3. Open `src/main/java/com/sgt/Main.java`.
4. Click the green ▶️ **Run** arrow next to the `main` method (or right-click
   the file → **Run 'Main.main()'**).
5. A login window pops up. **No Tomcat, no server config, no deployment
   steps — just Run.**

### Option B — From the command line with Maven

```bash
cd StudentGradeTrackerDesktop
mvn clean package
java -jar target/StudentGradeTracker.jar
```

The `mvn package` step bundles MySQL connector + FlatLaf into one runnable
jar (`maven-shade-plugin`), so `java -jar` is all you need afterward — no
classpath juggling.

## Step 4 — Log in and use it

- Username: `admin`, Password: `admin123`
- Tabs across the top: **Dashboard → Add Student → View Students → Reports
  → Graph Analytics → About**
- Add/Edit/Delete a student and every other tab (Dashboard stats, charts,
  reports) automatically refreshes.

### The Dashboard is a command center, not just a scoreboard

- **KPI chips are clickable** — Total Students, Class Average, and Pass Rate
  jump straight to View Students / Graph Analytics / Reports.
- **Needs Attention** lists every student currently at a D average or
  failing, worst-first, each with an **Open** button that edits them right
  from the dashboard — no need to go hunt for them in View Students.
- **Top Performers** is a live top-5 leaderboard, also click-to-open.
- A **Pass vs Fail donut** gives an at-a-glance visual of overall class
  health.
- The search box in the header jumps straight to a student by name or
  register number, and the quick-action buttons at the bottom get you to
  any other tab in one click.

---

## Feature Notes

- **Search & Filter**: the View Students tab has a live search box and a
  department dropdown filter (uses Swing's built-in `TableRowSorter`).
- **Sorting**: click any column header in View Students / Reports to sort
  by that column.
- **Export to Excel**: Reports tab → "Export to CSV / Excel" opens a save
  dialog; the resulting `.csv` opens directly in Excel.
- **Print / Export to PDF**: Reports tab → "Print Report" opens your
  operating system's native print dialog (JTable's built-in print
  support) — from there choose "Microsoft Print to PDF" (Windows) or
  "Save as PDF" (Mac) as the printer to get a PDF, no extra library needed.
- **Graphs**: bar chart (average/highest/lowest per student), pie chart
  (grade distribution), and a department-wise average bar chart — all
  drawn live with Java2D, no internet/CDN dependency at runtime.

## Grade Scale

| Average | Grade |
|---|---|
| 90–100 | A+ |
| 80–89  | A  |
| 70–79  | B  |
| 60–69  | C  |
| 50–59  | D  |
| < 50   | Fail |

## Troubleshooting

| Problem | Fix |
|---|---|
| Login window shows a "Database Error" | MySQL isn't running, or `db.properties` has the wrong host/port/credentials — check the console log line `[DBConnection] Connecting to <host>:<port>/<name>` to see what it actually tried |
| `Connection refused` / can't reach MySQL | Your `db.port` in `db.properties` doesn't match the port MySQL is actually listening on — confirm with `mysql -u root -p -e "SHOW VARIABLES LIKE 'port';"` and update `db.properties` (external copy next to the jar, if you're past the build step) |
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` when running from command line | You ran the plain (non-shaded) jar — use `mvn clean package` then run the jar from `target/`, which is the shaded one with dependencies bundled |
| App window looks like old-style plain Swing (not flat/modern) | FlatLaf dependency didn't download — check your internet connection and re-run Maven import |
| "Access denied for user" from MySQL | Double-check `db.user` / `db.password` in `db.properties` match your actual MySQL account |

This version completely removes Tomcat, Servlets, JSP, and any web
deployment step from the picture — MySQL is the only external service you
need running.
