package com.studentmanagement.launcher;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Dedicated Project Launcher application providing a launch screen
 * with pre-flight diagnostics and a prominent "Launch Application" button.
 */
public class ProjectLauncher extends Application {

    private static final String TITLE = "CampusCore - Project Launcher";

    @Override
    public void start(Stage primaryStage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/project-launcher.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, 580, 580);
            primaryStage.setTitle(TITLE);
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (IOException e) {
            System.err.println("Failed to start Project Launcher UI: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
