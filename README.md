# University ERP

A Java Swing desktop application for managing university courses, sections, enrollments, and grades. Students build a timetable and view results, instructors grade their assigned sections, and administrators manage the catalog, assign instructors, enroll students, and toggle maintenance mode.

The application uses FlatLaf for its interface, JDBC with MySQL Connector/J for database access, and BCrypt for application passwords. Two schemas on the same MySQL server separate sign-in records (`users_auth`) from academic records (`univ_erp`).

## 1. Get the project

The Windows setup uses PowerShell, Git, JDK 24, Maven 3.9.x, and a running MySQL 8 or later server with the classic `mysql.exe` client on PATH. Set `JAVA_HOME` to your JDK directory. The first build needs internet access to download Maven dependencies.

```powershell
git clone https://github.com/satyajeet-byte/University-ERP.git
cd University-ERP
java -version
mvn -version
mysql --version
```

Check that Maven reports Java 24. Run the remaining commands from this directory, alongside `pom.xml` and `run-erp.ps1`.

## 2. Initialize MySQL from PowerShell

The examples target a local server on TCP port 3306. Replace `root` with your local setup account if needed. It needs permission to create both databases, tables, and the expansion script's temporary installation procedure. Enter the MySQL password when prompted.

Check whether either database already exists:

```powershell
mysql -h 127.0.0.1 -P 3306 -u root -p -e "SELECT schema_name FROM information_schema.schemata WHERE schema_name IN ('users_auth','univ_erp');"
```

On a fresh instance the result is empty. If you already have a working installation, keep its data and continue to the launch instructions. For an intentional clean reinstall, see **Reset the demo databases** below.

Run the starter script once. These commands invoke the classic client from PowerShell and let Windows handle SQL file redirection, including the expansion script's delimiter changes.

```powershell
cmd /c "mysql --default-character-set=utf8mb4 -h 127.0.0.1 -P 3306 -u root -p < sql/01_demo.sql"
if ($LASTEXITCODE -ne 0) { throw "Demo setup failed. Check the first MySQL error." }
```

The starter includes four accounts, ten courses, and ten matched sections. To install the full demo, run the expansion once after the starter succeeds:

```powershell
cmd /c "mysql --default-character-set=utf8mb4 -h 127.0.0.1 -P 3306 -u root -p < sql/02_expand.sql"
if ($LASTEXITCODE -ne 0) { throw "Expansion failed. Check the first MySQL error." }
```

Both scripts print verification results. A fresh expanded installation has the following totals.

| Users | Instructors | Students | Courses | Sections | Enrollments | Grade rows |
|---:|---:|---:|---:|---:|---:|---:|
| 13 | 4 | 8 | 16 | 17 | 16 | 22 |

## 3. Launch the application

### Option A — Windows PowerShell

```powershell
.\run-erp.ps1
```

Enter your **MySQL credentials** at the PowerShell prompt. The launcher compiles the project, checks both databases, and opens the login window. To run only the build and connection check, use `.\run-erp.ps1 -CheckOnly`. If you use IntelliJ's bundled Maven, supply its path with `-Maven 'C:\path\to\maven3\bin\mvn.cmd'`.

### Option B — IntelliJ IDEA

1. Open the project root as a Maven project, select JDK 24 as the project SDK, and let IntelliJ import the dependencies from `pom.xml`.
2. Open **Run → Edit Configurations**. Create or select an **Application** configuration named **Main**. Set the main class to `edu.univ.erp.Main` and select the project module.
3. Open **Environment variables**. If hidden, enable it under **Modify options**. Add one row per variable using the names below.
4. Keep **Store as project file** unchecked for a configuration containing credentials. Click **Apply → OK**, select **Main**, and click **Run**.

| Variable | Value for a local installation |
|---|---|
| `ERP_DB_USER` | MySQL account with access to both schemas |
| `ERP_DB_PASSWORD` | That account's MySQL password |
| `ERP_DB_HOST` | Optional, defaults to `localhost` |
| `ERP_DB_PORT` | Optional, defaults to `3306` |

The supplied `DatabaseConnection.java` builds both JDBC URLs from the host, port, and schema names. These variables belong to the Java run configuration. A separate IntelliJ configuration for `edu.univ.erp.TestConnection` needs the same settings. The IntelliJ Database tool window is optional.

## 4. Sign in and check the demo

At the **University ERP login window**, use the public demo password **`CampusDemo1!`**. These accounts are for a local demonstration.

| Username | Available after | What to try |
|---|---|---|
| `stud1` | Starter | Open Grades and find the CS101 quiz score of 8. After expansion, MA201 has scores 9, 18, 24, and 33 with final grade A. |
| `stud2` | Starter | After expansion, enroll in MA201 to choose between two sections. DES240 shows how a full lab is handled. |
| `inst1` | Starter | View assigned CS sections and manage grades. |
| `admin1` | Starter | Add or edit a course, create a section, or toggle maintenance mode. |
| `inst_math` | Expansion | Open MA201 statistics for room B-201. The initial quiz average is 5.33. |

## Reset the demo databases

**This permanently deletes all accounts, grades, enrollments, and other records in both project schemas on the selected server.** Back up any work you need and close all running ERP windows. Confirm the server identity before running the reset.

```powershell
mysql -h 127.0.0.1 -P 3306 -u root -p -e "SELECT @@hostname, @@port, CURRENT_USER();"
```

When ready, drop the academic schema first because its profile tables reference authentication records:

```powershell
mysql -h 127.0.0.1 -P 3306 -u root -p -e "DROP DATABASE IF EXISTS univ_erp; DROP DATABASE IF EXISTS users_auth;"
if ($LASTEXITCODE -ne 0) { throw "Reset failed. Check the MySQL error before continuing." }
```

Repeat **step 2** to rebuild the data, then relaunch. Existing IntelliJ settings remain usable when the server, port, and MySQL credentials are the same.

## Troubleshooting

| Symptom | What to check |
|---|---|
| Missing database username or password | Check the exact variable names in the configuration you launched. For PowerShell, run the launcher and enter the MySQL credentials at its prompt. |
| Access denied or connection refused | Verify the server is running and test the same host, port, username, and password with the MySQL client. |
| Foreign-key or duplicate-key error during setup | Check the first failed statement. Run each complete script once in order. Use the reset procedure only for disposable data. |
| Maintenance banner appears unexpectedly | Check the saved value with the command below. If enabled, sign in as admin and disable maintenance. A failed settings read also puts the application in view-only mode. Check the connection error and restart after correcting it. |

```powershell
mysql -h 127.0.0.1 -P 3306 -u root -p -e "SELECT key_name, value FROM univ_erp.settings WHERE key_name='maintenance_mode';"
```

## Project layout

| Path | Purpose |
|---|---|
| `src/main/java/edu/univ/erp/` | Entry point and packages for access control, authentication, data access, domain classes, services, Swing screens, and utilities |
| `src/main/resources/` | Login screen image and application resources |
| `src/test/java/` | Java test sources |
| `sql/` | Starter and expanded demo scripts |
| `pom.xml` | Maven dependencies and Java target |
| `run-erp.ps1` | Windows build, connection check, and launch |
