package com.dms.controllers;

import com.dms.utils.UserSession;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class DashboardController {

    @FXML private Label usernameLabel;
    @FXML private Label roleLabel;

    // IMPORTANT: Ensure your dashboard.fxml uses a StackPane with fx:id="contentArea"
    @FXML private StackPane contentArea;

    @FXML private Button homeBtn;
    @FXML private Button studentsBtn;
    @FXML private Button roomsBtn;
    @FXML private Button dormBtn;

    @FXML
    public void initialize() {
        // 1. Get User Info using Singleton
        UserSession session = UserSession.getInstance();
        String username = session.getUsername();
        String role = session.getRole();

        // Fallback for testing if running Dashboard directly without Login
        if (username == null) username = "DebugUser";
        if (role == null) role = "Admin";

        usernameLabel.setText("User: " + username);
        roleLabel.setText("Role: " + role);

        applyAccessControl(role);

        // 2. Load the actual Home FXML file on startup
        showHome();
    }

    private void applyAccessControl(String role) {
        switch (role) {
            case "Admin" -> {
                // Admin sees everything, buttons enabled by default
            }
            case "Proctor" -> {
                // Proctors cannot manage students (Delete/Add), but can view rooms
                studentsBtn.setDisable(true);
            }
            case "Student" -> {
                // Students only see the Home page (where their room info is)
                // We disable the management buttons
                studentsBtn.setDisable(true);
                roomsBtn.setDisable(true);
                dormBtn.setDisable(true);

                // Optional: You can also hide them completely so they don't take up space:
                // studentsBtn.setVisible(false); studentsBtn.setManaged(false);
                // roomsBtn.setVisible(false); roomsBtn.setManaged(false);
                // dormBtn.setVisible(false); dormBtn.setManaged(false);
            }
        }
    }

    @FXML
    private void showHome() {
        // Loads the home.fxml we created earlier
        loadView("/fxml/home.fxml");
    }

    @FXML
    private void showStudents() {
        loadView("/fxml/students.fxml");
    }

    @FXML
    private void showRooms() {
        loadView("/fxml/rooms.fxml");
    }

    @FXML
    private void showDormMembers() {
        loadView("/fxml/dorm_members.fxml");
    }

    // Helper method to switch center content
    private void loadView(String path) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            Parent view = loader.load();

            // Clear previous content and set new content
            contentArea.getChildren().setAll(view);

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Could not load FXML file: " + path);
        }
    }

    @FXML
    private void logout() {
        // 1. Clear Session Data
        UserSession.getInstance().cleanUserSession();

        // 2. Return to Login Screen (Best Practice)
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Dormitory Management System - Login");
            stage.centerOnScreen();
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            // Fallback if login.fxml is missing
            System.exit(0);
        }
    }
}