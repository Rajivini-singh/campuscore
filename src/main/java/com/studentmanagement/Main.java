package com.studentmanagement;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Main application launcher for the Student Management System.
 * Loads the modular FXML layout and styles for Phase 1.
 */
public class Main extends Application {

    private static final String APP_TITLE = "Student Management System";
    private static final double MIN_WIDTH = 980;
    private static final double MIN_HEIGHT = 640;
    private static final double DEFAULT_WIDTH = 1180;
    private static final double DEFAULT_HEIGHT = 740;

    @Override
    public void start(Stage primaryStage) {
        if (!com.studentmanagement.util.AppLock.acquireLock()) {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING);
            alert.setTitle("Application Already Running");
            alert.setHeaderText("Single Instance Constraint");
            alert.setContentText("An instance of Student Management System is already running.\n\n" +
                    "To prevent data file write conflicts, only one instance can run at a time.\n\n" +
                    "Please switch to the currently active application window.");
            alert.showAndWait();
            javafx.application.Platform.exit();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main-layout.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, DEFAULT_WIDTH, DEFAULT_HEIGHT);

            primaryStage.setTitle(APP_TITLE);
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(MIN_WIDTH);
            primaryStage.setMinHeight(MIN_HEIGHT);
            primaryStage.centerOnScreen();
            primaryStage.setOnCloseRequest(event -> com.studentmanagement.util.AppLock.releaseLock());
            primaryStage.show();
        } catch (IOException e) {
            System.err.println("Failed to launch application UI: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
