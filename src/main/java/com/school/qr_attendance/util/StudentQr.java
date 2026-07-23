package com.school.qr_attendance.util;

public class StudentQr {

    public record Card(
            String name,
            String studentId,
            String program,
            String academicYear,
            String nrc
    ) {}

    public static Card parse(String qrText) {

        String[] parts = qrText.split(",");

        if (parts.length != 4) {
            throw new IllegalArgumentException("Invalid QR format");
        }

        String name = normalize(parts[0]);

        String studentPart = normalize(parts[1]);

        int openParenIndex = studentPart.indexOf("(");
        int closeParenIndex = studentPart.indexOf(")");
        if (openParenIndex == -1 || closeParenIndex == -1 || closeParenIndex < openParenIndex) {
            throw new IllegalArgumentException("Invalid student/program format in QR");
        }

        String rawStudentId = studentPart.substring(0, openParenIndex).trim();
        String studentId = rawStudentId.replace(" ", "");

        String program = studentPart
                .substring(openParenIndex + 1, closeParenIndex)
                .trim();

        String academicYear = parts[2].trim();

        String nrc = parts[3].trim();

        return new Card(name, studentId, program, academicYear, nrc);
    }

    private static String normalize(String s) {
        return s.trim().replaceAll("\\s+", " ");
    }
}