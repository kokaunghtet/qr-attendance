package com.school.qr_attendance.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class StudentAttendanceRow {

    private final StringProperty studentId = new SimpleStringProperty();
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty program = new SimpleStringProperty();
    private final StringProperty status = new SimpleStringProperty("");
    private final StringProperty scanTime = new SimpleStringProperty("");

    public StudentAttendanceRow(String studentId, String name, String program,
                                String status, String scanTime) {

        this.studentId.set(studentId);
        this.name.set(name);
        this.program.set(program);
        this.status.set(status == null ? "" : status);
        this.scanTime.set(scanTime == null ? "" : scanTime);
    }

    public StringProperty studentIdProperty() { return studentId; }
    public StringProperty nameProperty() { return name; }
    public StringProperty programProperty() { return program; }
    public StringProperty statusProperty() { return status; }
    public StringProperty scanTimeProperty() { return scanTime; }
}