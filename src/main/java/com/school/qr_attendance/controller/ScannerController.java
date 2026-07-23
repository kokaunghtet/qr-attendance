package com.school.qr_attendance.controller;

import com.school.qr_attendance.dao.AttendanceDailyDAO;
import com.school.qr_attendance.dao.ReportDAO;
import com.school.qr_attendance.dao.StudentDAO;
import com.school.qr_attendance.service.QrWebcamService;
import com.school.qr_attendance.util.StudentQr;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import com.school.qr_attendance.model.StudentAttendanceRow;

public class ScannerController {

    @FXML private ImageView cameraView;
    @FXML private Label statusLabel;
    @FXML private Button startBtn;
    @FXML private Button stopBtn;

    @FXML private TableView<StudentAttendanceRow> scannedTable;
    @FXML private TableColumn<StudentAttendanceRow, String> colName;
    @FXML private TableColumn<StudentAttendanceRow, String> colProgram;
    @FXML private TableColumn<StudentAttendanceRow, String> colStatus;
    @FXML private TableColumn<StudentAttendanceRow, String> colTime;

    private final ObservableList<StudentAttendanceRow> rows = FXCollections.observableArrayList();

    private QrWebcamService webcamService;

    private final StudentDAO studentDAO = new StudentDAO();
    private final AttendanceDailyDAO attendanceDAO = new AttendanceDailyDAO();

    private final ReportDAO reportDAO = new ReportDAO();

    @FXML
    private void initialize() {
        webcamService = new QrWebcamService(cameraView);

        webcamService.setOnStatus(msg ->
                Platform.runLater(() -> statusLabel.setText(msg))
        );

        webcamService.setOnQrDecoded(qrText -> {
            try {
                var card = StudentQr.parse(qrText);

                String studentId = card.studentId();

                if (!studentDAO.studentExists(studentId)) {
                    Platform.runLater(() ->
                            statusLabel.setText("Student not found: " + studentId)
                    );
                    return;
                }

                attendanceDAO.markPresentToday(studentId);

                Platform.runLater(() ->
                        statusLabel.setText("Present today: " + card.name() + " | " + studentId)
                );

                loadAllWithToday();

            } catch (IllegalArgumentException e) {
                Platform.runLater(() ->
                        statusLabel.setText("Invalid QR: " + e.getMessage())
                );
            } catch (Exception e) {
                Platform.runLater(() ->
                        statusLabel.setText("Scan failed: " + e.getMessage())
                );
            }
        });

        colName.setCellValueFactory(d -> d.getValue().nameProperty());
        colProgram.setCellValueFactory(d -> d.getValue().programProperty());
        colStatus.setCellValueFactory(d -> d.getValue().statusProperty());
        colTime.setCellValueFactory(d -> d.getValue().scanTimeProperty());

        scannedTable.setItems(rows);
        scannedTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        loadAllWithToday();
    }

    private void loadAllWithToday() {
        new Thread(() -> {
            try {
                var list = reportDAO.getAllStudentsWithTodayStatus();
                Platform.runLater(() -> rows.setAll(list));
            } catch (Exception e) {
                Platform.runLater(() -> statusLabel.setText("Load failed: " + e.getMessage()));
            }
        }, "load-all-with-today").start();
    }

    @FXML
    private void onStart() {
        startBtn.setDisable(true);
        stopBtn.setDisable(false);
        webcamService.start();
    }

    @FXML
    private void onStop() {
        webcamService.stop();
        cameraView.setImage(null);
        startBtn.setDisable(false);
        stopBtn.setDisable(true);
    }

    @FXML
    private void onCloseDay() {
        webcamService.stop();
        cameraView.setImage(null);
        startBtn.setDisable(false);
        stopBtn.setDisable(true);

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Close Day");
        confirm.setHeaderText("Mark all unscanned students as Absent for today?");
        confirm.setContentText("This will insert Absent for everyone who was not scanned today.");

        var result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) return;

        new Thread(() -> {
            try {
                int count = attendanceDAO.markUnscannedAbsentToday();
                Platform.runLater(() -> {
                    statusLabel.setText("Closed day: marked Absent for " + count + " students.");
                    loadAllWithToday();
                });
            } catch (Exception e) {
                Platform.runLater(() ->
                        statusLabel.setText("Close day failed: " + e.getMessage())
                );
            }
        }, "close-day-thread").start();
    }
}

