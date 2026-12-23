# H&M Teams — Java Swing + MySQL

A Java Swing desktop application for managing students, teachers, courses, assignments, course material, submissions, grades and notifications.

## Architecture

The existing Swing screens and visual design are retained. The application follows this three-tier flow:

```text
User -> ui (presentation) -> business (controllers and domain models)
                           -> data (facades and JDBC) -> MySQL
```

- `src/hmteams/ui/`: Swing screens that collect input and display data.
- `src/hmteams/business/`: role controllers, domain models (`model/`), and shared utilities (`util/`). Controllers validate input and apply business rules.
- `src/hmteams/data/`: role facades, JDBC connection management, and shared SQL mapping/file-storage helpers.

The UI calls the business tier, and business controllers call the data tier. Facades contain SQL and map database rows to domain objects. Database connection settings and behavior remain unchanged.

## Database setup

1. Start MySQL in XAMPP (or another MySQL 8 / compatible MariaDB installation).
2. Open phpMyAdmin, choose **Import**, and import `db/hm_teams.sql`. The script creates the `hm_teams` database and its tables and demo rows. **Note:** the script drops and recreates its project tables, so back up any existing data before importing it again.
3. The default connection is `localhost:3306`, database `hm_teams`, user `root`, blank password. If your local settings differ, configure environment variables before launching:
   - `HM_TEAMS_DB_URL` (default `jdbc:mysql://localhost:3306/hm_teams?useSSL=false`)
   - `HM_TEAMS_DB_USER` (default `root`)
   - `HM_TEAMS_DB_PASSWORD` (default blank)

The same settings can be supplied as Java system properties `hmteams.db.url`, `hmteams.db.user` and `hmteams.db.password`.

## Build and run

1. Keep the `lib/mysql-connector-j-26.10.0.jar` file in the `lib` folder.
2. Run `compile.bat`.
3. Run `run.bat`.

Or compile from a terminal:

```bash
javac -encoding UTF-8 -d out -cp "lib/*" $(find src -name "*.java")
java -cp "out:lib/*" hmteams.Main
```

On Windows PowerShell/CMD, use `;` instead of `:` in the runtime classpath.

## Demo accounts

- Administrator: `1001` / `admin123`
- Teacher: `2001` / `teacher123`
- Student: `04072413001` / `student123`

## What is persisted

- User accounts and student/teacher profile details
- Courses, teacher assignments and student enrolments
- Assignments, their recipients, reference files and reference links
- Course materials, links and attached file contents
- Every submission version, its link, file contents, submission time, grade and feedback
- Notifications created when assignments or course material are uploaded

Files are stored as BLOB data in the existing `*_file` tables. When a screen needs to open an attachment, the facade writes the stored bytes to a temporary local file and passes that file to the existing Swing attachment-opening code.

## Current scope and limitations

This update connects the existing Swing screens and existing implemented workflows to the MySQL schema without redesigning the UI. It does not add new screens or new product features that are not already present in the Swing prototype. In particular, the SRS describes additional capabilities such as email verification/MFA, password reset, login lockout, PDF conversion, deadline reminders, and an in-system autosaving document editor; those are not implemented by the current Swing screens and are not silently represented as completed here. The camera button remains a prototype placeholder, as before.

## Large attachments

For files up to 2 MB, set `max_allowed_packet=16M` under `[mysqld]` in `xampp\mysql\bin\my.ini`, then restart MySQL.
