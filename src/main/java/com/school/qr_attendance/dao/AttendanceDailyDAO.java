package com.school.qr_attendance.dao;

import com.school.qr_attendance.db.DB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class AttendanceDailyDAO {

    public void markPresentToday(String studentId) throws Exception {

        String sql = """
            INSERT INTO attendance_daily(att_date, student_id, status, scan_time)
            VALUES (CURDATE(), ?, 'P', ?)
            ON DUPLICATE KEY UPDATE
                status = 'P',
                scan_time = VALUES(scan_time)
        """;

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));

            ps.executeUpdate();
        }
    }


    public int markUnscannedAbsentToday() throws Exception {

        String sql = """
            INSERT INTO attendance_daily (att_date, student_id, status, scan_time)
            SELECT CURDATE(), s.student_id, 'A', ?
            FROM students s
            LEFT JOIN attendance_daily a
                ON a.att_date = CURDATE()
                AND a.student_id = s.student_id
            WHERE a.student_id IS NULL
        """;

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));

            return ps.executeUpdate();
        }
    }
}