# University ERP

University ERP is a Java desktop application for course registration and grading. A student can pick a section and see it on their timetable. The instructor assigned to that section can record marks, and the student can sign back in to see the result.

| Role | What you can do |
|---|---|
| Student | Browse courses, enroll in an available section, drop an eligible enrollment, and view grades and a timetable. |
| Instructor | View assigned sections, record assessment scores and final grades, and compare class averages. |
| Administrator | Manage courses and sections, assign instructors, enroll students, and turn maintenance mode on or off. |

**Built with** Java 24, Swing, FlatLaf, Maven, MySQL Connector/J, and BCrypt. The application uses two databases on the same MySQL server. `users_auth` holds accounts and password hashes. `univ_erp` holds academic records and settings.

## First run on Windows

Complete steps 1 and 2 once, then choose either launch method in step 3. For future sessions, start MySQL and go straight to step 3.

### 1. Clone and check prerequisites

Install Git, JDK 24, Maven 3.9.x, and MySQL Server 8 or later with the classic MySQL command-line client. Start the MySQL server. Open PowerShell and run:

```powershell
git clone https://github.com/satyajeet-byte/University-ERP.git
cd University-ERP
java -version
mvn -version
mysql --version
```

Check that Maven reports **Java version 24**. If it uses another JDK, set `JAVA_HOME` to your JDK 24 installation directory. Run the remaining commands from the folder containing `pom.xml`. The first build downloads dependencies.

### 2. Create the demo databases from PowerShell

These commands connect to local MySQL on port 3306. Each password prompt asks for the **MySQL account password**. The example uses `root`; another setup account can be used if it can create the databases, tables, and stored procedure used by the scripts.

First check for an existing installation:

```powershell
mysql -h 127.0.0.1 -P 3306 -u root -p -e "SELECT schema_name FROM information_schema.schemata WHERE schema_name IN ('users_auth','univ_erp');"
```

**If the result is empty**, run the starter script below. **If both databases already work**, skip to step 3. If the result shows a partial installation, inspect it before continuing. The [reset instructions](#reset-the-demo-databases) are for databases you intend to erase.

```powershell
cmd /c "mysql --default-character-set=utf8mb4 -h 127.0.0.1 -P 3306 -u root -p < sql/01_demo.sql"
if ($LASTEXITCODE -ne 0) { throw "Starter setup failed. Check the first MySQL error." }
```

This creates both schemas and seeds **4 users, 10 courses, and 10 sections**. For the full demo, run the expansion once after the starter succeeds:

```powershell
cmd /c "mysql --default-character-set=utf8mb4 -h 127.0.0.1 -P 3306 -u root -p < sql/02_expand.sql"
if ($LASTEXITCODE -ne 0) { throw "Expansion failed. Check the first MySQL error." }
```

Paste both commands directly into PowerShell. The `cmd /c` wrapper handles input redirection on Windows. Each script prints its verification results. A newly expanded database should show:

| Users | Instructors | Students | Courses | Sections | Enrollments | Grade rows |
|---:|---:|---:|---:|---:|---:|---:|
| 13 | 4 | 8 | 16 | 17 | 16 | 22 |

### 3. Launch the application

**Option A — PowerShell**

```powershell
.\run-erp.ps1
```

Enter your MySQL credentials when prompted. The launcher compiles the project, checks both databases, and opens the ERP login window. To check the connections without opening the app, run `.\run-erp.ps1 -CheckOnly`. A successful check prints both lines:

```text
Auth DB Connected Successfully!
ERP DB Connected Successfully!
```

**Option B — IntelliJ IDEA**

1. Open the cloned folder, import `pom.xml` as a Maven project, and set the project SDK to **JDK 24**.
2. Go to **Run → Edit Configurations → + → Application**. Name it **Main**, choose the project module, and enter `edu.univ.erp.Main` as the main class.
3. Open **Environment variables**. If the field is hidden, enable it under **Modify options**. Add the two required entries below.
4. Leave **Store as project file** unchecked for configurations containing a password. Click **Apply → OK** and run **Main**.

| Environment variable | Required? | Value |
|---|---|---|
| `ERP_DB_USER` | Yes | Your MySQL username with access to both project databases |
| `ERP_DB_PASSWORD` | Yes | The password for that MySQL account |
| `ERP_DB_HOST` | Optional | Defaults to `localhost` |
| `ERP_DB_PORT` | Optional | Defaults to `3306` |

`DatabaseConnection.java` builds both JDBC URLs from the host and port. For a different server, use the same host and port in step 2 and in the application environment. If you create a separate IntelliJ run configuration for `edu.univ.erp.TestConnection`, give it the same environment variables.

### 4. Sign in and try the demo

At the **University ERP login window**, use **`CampusDemo1!`** as the application password for the seeded accounts. These are public, synthetic accounts for a local demo.

| Sign in as | What to check |
|---|---|
| `stud1` | Open **Grades**. In the starter dataset, CS101 has a quiz score of **8**. In the expanded dataset, MA201 has scores **9, 18, 24, 33** and final grade **A**. |
| `stud2` | With the expansion installed, click **Enroll** for MA201 and choose a section. Open **Timetable** to see its room and meeting time. |
| `inst1` | Open an assigned CS section to enter grades. |
| `inst_math` | With the expansion installed, open **Class Statistics** for MA201 in room B-201. The initial quiz average is **5.33**. |
| `admin1` | Open **System Settings** to toggle maintenance mode. Turn it off again before trying student enrollment or grade updates. |

## Reset the demo databases

**Resetting permanently deletes the records in both project databases, including accounts, grades, and enrollments added after setup.** Back up anything you need and close all ERP windows. Confirm the target server before proceeding:

```powershell
mysql -h 127.0.0.1 -P 3306 -u root -p -e "SELECT @@hostname, @@port, CURRENT_USER();"
```

For an intentional reset, drop the academic database first because its student and instructor tables reference authentication records:

```powershell
mysql -h 127.0.0.1 -P 3306 -u root -p -e "DROP DATABASE IF EXISTS univ_erp; DROP DATABASE IF EXISTS users_auth;"
if ($LASTEXITCODE -ne 0) { throw "Reset failed. Check the MySQL error before continuing." }
```

Run the two import commands in **step 2** again, starting with `01_demo.sql`. Check the final counts and relaunch. You can reuse the same IntelliJ configuration when the MySQL server and credentials stay the same.

## Troubleshooting

| Symptom | What to check |
|---|---|
| PowerShell cannot find `mysql` or `mvn` | Add the tool's `bin` directory to PATH and open a new terminal. For IntelliJ's bundled Maven, the launcher also accepts `-Maven 'C:\path\to\maven3\bin\mvn.cmd'`. |
| Maven reports an invalid target release | Run `mvn -version` and point `JAVA_HOME` at JDK 24. |
| Java asks for database credentials | Set `ERP_DB_USER` and `ERP_DB_PASSWORD` on the configuration you actually launch, or use the PowerShell launcher. |
| Access denied or connection refused | Try the server-identity command above using the same host, port, and username as the app. Check the password, running server, and access to both schemas. |
| Duplicate-key or foreign-key error during import | Inspect the first error. Run the complete starter script once, followed by the complete expansion once. Use the reset procedure only when you want to discard the existing data. |
| An unexpected maintenance banner appears | Query the setting below. If it is `true`, disable maintenance as `admin1`. If it is `false`, check for a settings-read error in the app, verify its connection, and restart it. |

```powershell
mysql -h 127.0.0.1 -P 3306 -u root -p -e "SELECT key_name, value FROM univ_erp.settings WHERE key_name='maintenance_mode';"
```

## Project guide

| Location | Contents |
|---|---|
| [src/main/java/edu/univ/erp/](src/main/java/edu/univ/erp/) | Application entry point, role checks, authentication, database operations, domain classes, services, Swing screens, and utilities |
| [src/main/resources/](src/main/resources/) | Login screen image |
| [sql/](sql/) | Starter and expansion scripts with verification queries |
| [pom.xml](pom.xml) | Maven dependencies and Java compiler settings |
| [run-erp.ps1](run-erp.ps1) | Windows launcher and connection check |

## Contributor

**Satyajeet Singh** · [@satyajeet-byte](https://github.com/satyajeet-byte)
