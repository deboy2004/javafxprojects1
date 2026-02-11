package com.dms.controllers;

import com.dms.database.Database;
import com.dms.utils.UserSession;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginController {

    @FXML private TextField usernameField; // Holds "Full Name" for Students
    @FXML private PasswordField passwordField; // Holds "Student ID" for Students
    @FXML private ComboBox<String> roleBox;

    // ==========================
    // INITIALIZE
    // ==========================
    @FXML
    public void initialize() {
        roleBox.getItems().addAll("Student", "Proctor", "Admin");
        // Default to Student for convenience
        roleBox.getSelectionModel().select("Student");
    }

    // ==========================
    // LOGIN HANDLER
    // ==========================
    @FXML
    private void handleLogin() {

        // For Students: inputName = Full Name, inputPassword = Student ID
        // For Admin: inputName = Username, inputPassword = Password
        String inputName = usernameField.getText().trim();
        String inputPassword = passwordField.getText().trim();
        String role = roleBox.getSelectionModel().getSelectedItem();

        // 1. Basic Validation
        if (inputName.isEmpty() || role == null) {
            showAlert("Validation Error", "Username/Name and Role are required.");
            return;
        }

        // 2. Logic Split based on Role
        boolean loginSuccess = false;

        if ("Student".equals(role)) {
            // For Student: Password field is required (it holds the Student ID)
            if (inputPassword.isEmpty()) {
                showAlert("Validation Error", "Please enter your Student ID in the password field.");
                return;
            }
            // Check Name AND ID
            loginSuccess = authenticateStudent(inputName, inputPassword);
        } else {
            // Admin/Proctor Login
            if (inputPassword.isEmpty()) {
                showAlert("Validation Error", "Password is required for " + role + "s.");
                return;
            }
            loginSuccess = authenticateUser(inputName, inputPassword, role);
        }

        // 3. Finalize Login
        if (loginSuccess) {

            // IMPORTANT: If it is a student, we store the ID (inputPassword) in the session.
            // This is because HomeController uses the session username to find the room number.
            String sessionUser = "Student".equals(role) ? inputPassword : inputName;

            UserSession.getInstance().login(sessionUser, role);

            loadDashboard();
        }
    }

    // ==========================
    // AUTHENTICATE STUDENT
    // ==========================
    private boolean authenticateStudent(String fullName, String studentId) {
        // Updated Query: Checks if BOTH Full Name and ID match a record
        String sql = "SELECT student_id FROM students WHERE full_name = ? AND student_id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, fullName);
            stmt.setString(2, studentId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return true; // Match found
            } else {
                showAlert("Login Failed", "Name and Student ID do not match our records.");
                return false;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Connection failed: " + e.getMessage());
            return false;
        }
    }

    // ==========================
    // AUTHENTICATE ADMIN / PROCTOR
    // ==========================
    private boolean authenticateUser(String username, String password, String role) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND role = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, role);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return true; // Match found
            } else {
                showAlert("Login Failed", "Incorrect username, password, or role.");
                return false;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Connection failed: " + e.getMessage());
            return false;
        }
    }

    // ==========================
    // LOAD DASHBOARD
    // ==========================
    private void loadDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Dormitory Management System - Dashboard");
            stage.centerOnScreen();
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("System Error", "Failed to load dashboard: " + e.getMessage());
        }
    }

    // ==========================
    // ALERT HELPER
    // ==========================
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}