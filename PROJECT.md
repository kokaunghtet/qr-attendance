# QR Attendance — Project Overview

A **JavaFX desktop application** for recording student attendance by scanning QR codes with a webcam. Students are identified from QR content (name, date of birth, class); the app marks them **Present** for the current day and supports **closing the day** by marking all unscanned students as **Absent**.

---

## Tech Stack

| Layer | Technology                                                          |
|-------|---------------------------------------------------------------------|
| **UI** | JavaFX 24, FXML, CSS                                                |
| **Build** | Maven, Java 24                                                      |
| **Webcam** | [webcam-capture](https://github.com/sarxos/webcam-capture) (Sarxos) |
| **QR decoding** | [ZXing](https://github.com/zxing/zxing) (core + javase)             |
| **Database** | MySQL (Connector/J 9.3.0)                                           |

---

## Project Structure

```
qr_attendance/
├── pom.xml
├── mvnw, mvnw.cmd
├── .mvn/
├── src/main/
│   ├── java/com/school/qr_attendance/
│   │   ├── Launcher.java           # Entry point: launches HelloApplication
│   │   ├── HelloApplication.java   # JavaFX app: loads scanner.fxml, applies style.css
│   │   ├── controller/
│   │   │   └── ScannerController.java   # FXML controller: camera, table, actions
│   │   ├── dao/
│   │   │   ├── StudentDAO.java          # Lookup student by name, DOB, class
│   │   │   ├── AttendanceDailyDAO.java # Mark present / mark unscanned absent
│   │   │   └── ReportDAO.java           # All students with today’s status
│   │   ├── db/
│   │   │   └── DB.java                  # JDBC connection (MySQL)
│   │   ├── model/
│   │   │   └── StudentAttendanceRow.java # Table row: id, name, class, status, time
│   │   ├── service/
│   │   │   └── QrWebcamService.java     # Webcam capture + ZXing QR decode loop
│   │   └── util/
│   │       └── StudentQr.java           # Parse QR text → Card(name, dob, className)
│   └── resources/
│       ├── fxml/
│       │   └── scanner.fxml             # Main UI layout (BorderPane, camera + table)
│       └── css/
│           └── style.css                # Theming (cards, buttons, table)
└── target/                               # Build output
```

---

## Database

- **URL:** `jdbc:mysql://localhost:3306/attendance_db?serverTimezone=UTC`
- **Credentials:** Configured in `com.school.qr_attendance.db.DB` (user `root`, password `mysqlpsw` — should be externalized for production).

### Inferred schema (from DAOs)

- **`students`**  
  - `student_id` (PK), `name`, `dob` (date), `class_name`.

- **`attendance_daily`**  
  - `att_date`, `student_id`, `status`, `scan_time`.  
  - `status`: `'P'` = Present, `'A'` = Absent.  
  - Unique on `(att_date, student_id)` for “one record per student per day” (used with `ON DUPLICATE KEY UPDATE` when marking present).

You need to create `attendance_db` and these tables (with appropriate keys) before running the app.

---

## How It Works

1. **Start**  
   User clicks **Start Scan**. The app opens the default webcam, shows the live feed in the left panel, and runs a background thread that captures frames and decodes QR codes with ZXing.

2. **QR format**  
   QR content must be plain text with lines like:
   - `Name: <student name>`
   - `Date of Birth: <d.M.uuuu>` (e.g. `15.3.2010`)
   - `Class: <class name>`

   `StudentQr.parse()` extracts these and returns a `Card(name, dob, className)`.

3. **Lookup and mark present**  
   For each decoded QR:
   - `StudentDAO.findStudentId(name, dob, className)` finds the `student_id` in `students`.
   - If not found, a “Not found in DB” message is shown.
   - If found, `AttendanceDailyDAO.markPresentToday(studentId)` inserts/updates today’s row with status `'P'` and current `scan_time`.

4. **Table**  
   The right panel shows “Scanned Today”: all students with their **today’s** status (Present/Absent or empty) and scan time. `ReportDAO.getAllStudentsWithTodayStatus()` feeds this list; it’s refreshed after each successful scan and after “Close Day”.

5. **Cooldown**  
   The same QR is not processed again within 1.5 seconds (avoids duplicate marks from a single hold in front of the camera).

6. **Close Day**  
   **Close Day (Mark Absent)** asks for confirmation, then `AttendanceDailyDAO.markUnscannedAbsentToday()` inserts `att_date = CURDATE()`, `status = 'A'` for every student who has no row for today. The table is reloaded afterward.

---

## UI Summary

- **Top:** Title “QR Attendance Scanner” and a status pill (e.g. “Ready.”, “Scanning…”, “Present today: …”).
- **Center:** Split pane: left = camera `ImageView`, right = table (ID, Name, Class, Status, Time).
- **Bottom:** **Start Scan**, **Stop Scan**, **Close Day (Mark Absent)**.

Styling is in `style.css` (cards, primary/secondary/danger buttons, modern table look).

---

## Running the Application

- **From IDE:** Run `Launcher` (or `HelloApplication`) as the main class.
- **From Maven:**  
  `mvn clean javafx:run`  
  (The `javafx-maven-plugin` in `pom.xml` is configured with `HelloApplication` as main class.)

**Requirements:** Java 25+, MySQL with `attendance_db` and tables created, a default webcam for scanning.

---

## Security / Configuration Notes

- Database URL, user, and password are hardcoded in `DB.java`. For any non-local use, move them to configuration (e.g. environment variables or a config file) and do not commit secrets.
- No authentication is implemented in the app; access control is by who can run the desktop application and reach the database.

---

## Summary

| Item | Description |
|------|-------------|
| **Purpose** | Record daily attendance by scanning student QR codes via webcam. |
| **Entry point** | `Launcher` or `HelloApplication`. |
| **Main screen** | Scanner UI backed by `ScannerController` and `scanner.fxml`. |
| **Data flow** | Webcam → ZXing → `StudentQr` → `StudentDAO` + `AttendanceDailyDAO` → MySQL; report via `ReportDAO`. |
| **QR format** | Text lines: `Name:`, `Date of Birth:` (d.M.uuuu), `Class:`. |

This document reflects the project as of the current codebase review.
