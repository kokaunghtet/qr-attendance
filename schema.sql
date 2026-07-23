CREATE DATABASE IF NOT EXISTS attendance_db;
USE attendance_db;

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

INSERT INTO students
(student_id, name, program, academic_year, nrc_id)
VALUES
('MUB-1661', 'Mg Mg', 'FC', '2025-2026', '9/LaWaNa(N)111111');