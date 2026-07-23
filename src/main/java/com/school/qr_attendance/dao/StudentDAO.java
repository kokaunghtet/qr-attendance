package com.school.qr_attendance.dao;

import com.school.qr_attendance.db.DB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class StudentDAO {

    public String findStudentId(String studentId) throws Exception {

        String sql = """
            SELECT student_id
            FROM students
            WHERE student_id = ?
            LIMIT 1
        """;

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("student_id") : null;
            }
        }
    }

    public boolean studentExists(String studentId) throws Exception {

        String sql = "SELECT 1 FROM students WHERE student_id = ?";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}