# QR Attendance System

A JavaFX desktop application for recording student attendance by scanning QR codes with a webcam.

![Preview](screenshots/preview.png)

## Features

- **QR Code Scanning** — Real-time webcam feed with ZXing QR decoding
- **Student Lookup** — Validates scanned students against MySQL database
- **Daily Attendance** — Marks students Present on scan, Absent on day close
- **Live Table** — Shows all students with today's attendance status
- **Cooldown** — Prevents duplicate marks within 1.5 seconds

## Tech Stack

| Layer | Technology |
|-------|------------|
| UI | JavaFX 24, FXML, CSS |
| Build | Maven, Java 24 |
| Webcam | [JavaCV](https://github.com/bytedeco/javacv) (OpenCV grabber) |
| QR Decoding | [ZXing](https://github.com/zxing/zxing) 3.5.3 |
| Database | MySQL (Connector/J 9.3.0) |

## Prerequisites

- Java 24+
- MySQL 8.x
- Webcam (for scanning)

## Database Setup

1. Create the database and tables:

```bash
mysql -u root -p < schema.sql
```

2. Or manually run the SQL:

```sql
CREATE DATABASE IF NOT EXISTS attendance_db;

CREATE TABLE students (
    student_id VARCHAR(20) PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    program VARCHAR(20),
    academic_year VARCHAR(9),
    nrc_id VARCHAR(30) UNIQUE
);

CREATE TABLE attendance_daily (
    att_date DATE NOT NULL,
    student_id VARCHAR(20) NOT NULL,
    status ENUM('P','A') DEFAULT 'P',
    scan_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (att_date, student_id),
    FOREIGN KEY (student_id) REFERENCES students(student_id)
);

INSERT INTO students (student_id, name, program, academic_year, nrc_id)
VALUES ('MUB-1661', 'Mg Mg', 'FC', '2025-2026', '9/LaWaNa(N)111111');
```

## Configuration

Database credentials can be configured via environment variables:

| Variable | Default |
|----------|---------|
| `DB_URL` | `jdbc:mysql://localhost:3306/attendance_db?serverTimezone=UTC` |
| `DB_USER` | `root` |
| `DB_PASSWORD` | `mysqlpsw` |

Copy `.env.example` to `.env` and update values:

```bash
cp .env.example .env
```

## Running the Application

**From Maven:**

```bash
mvn clean javafx:run
```

**From IDE:**

Run `Launcher` or `HelloApplication` as the main class.

## QR Code Format

QR codes must contain comma-separated text:

```
Name,StudentId(Program),AcademicYear,NRC
```

**Example:**

```
Mg Tint Htut Aung,MUB-1661(FC),2025-2026,9/LaWaNa(N)302740
```

| Field | Description |
|-------|-------------|
| Name | Student's full name |
| StudentId | Unique student ID |
| Program | Program/class code (in parentheses) |
| AcademicYear | Academic year (e.g., 2025-2026) |
| NRC | National Registration Card number |

## Usage

1. **Start Scan** — Click "Start Scan" to activate the webcam
2. **Scan QR** — Hold student QR code in front of webcam
3. **View Status** — Table updates with Present/Absent status
4. **Close Day** — Click "Close Day (Mark Absent)" to mark unscanned students Absent

## Project Structure

```
qr-attendance/
├── pom.xml
├── mvnw / mvnw.cmd
├── qr_attendance.sql
├── .env.example
└── src/main/
    ├── java/com/school/qr_attendance/
    │   ├── Launcher.java
    │   ├── HelloApplication.java
    │   ├── controller/ScannerController.java
    │   ├── dao/
    │   │   ├── StudentDAO.java
    │   │   ├── AttendanceDailyDAO.java
    │   │   └── ReportDAO.java
    │   ├── db/DB.java
    │   ├── model/StudentAttendanceRow.java
    │   ├── service/QrWebcamService.java
    │   └── util/StudentQr.java
    └── resources/
        ├── fxml/scanner.fxml
        └── css/style.css
```

## License

MIT
