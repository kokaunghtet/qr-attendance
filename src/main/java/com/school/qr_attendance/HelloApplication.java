package com.school.qr_attendance;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/scanner.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add("/css/style.css");
        stage.setTitle("Student QR Attendance");
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }
}
