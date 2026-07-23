package com.school.qr_attendance.dao;

import com.school.qr_attendance.db.DB;
import com.school.qr_attendance.model.StudentAttendanceRow;

import java.sql.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    public List<StudentAttendanceRow> getAllStudentsWithTodayStatus() throws Exception {

        String sql = """
            SELECT s.student_id,
                   s.name,
                   s.program,
                   a.status,
                   a.scan_time
            FROM students s
            LEFT JOIN attendance_daily a
                ON a.student_id = s.student_id
               AND a.att_date = CURDATE()
            ORDER BY s.program, s.name
        """;

        DateTimeFormatter tf = DateTimeFormatter.ofPattern("MMM dd | hh:mm:ss a");

        List<StudentAttendanceRow> out = new ArrayList<>();

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String id = rs.getString("student_id");
                String name = rs.getString("name");
                String program = rs.getString("program");

                String rawStatus = rs.getString("status");
                String displayStatus = toDisplayStatus(rawStatus);

                Timestamp ts = rs.getTimestamp("scan_time");

                String timeStr = "";
                if (ts != null) {
                    timeStr = Instant.ofEpochMilli(ts.getTime())
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime()
                            .format(tf);
                }

                out.add(new StudentAttendanceRow(id, name, program, displayStatus, timeStr));
            }
        }

        return out;
    }

    private String toDisplayStatus(String raw) {
        if (raw == null) return "";

        return switch (raw) {
            case "P" -> "Present";
            case "A" -> "Absent";
            default -> raw;
        };
    }
}