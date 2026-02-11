package com.dms.controllers;

import com.dms.database.Database;
import com.dms.models.Student;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class StudentsController {

    // ===== Form Fields =====
    @FXML private TextField studentIdField;
    @FXML private TextField nameField;
    @FXML private TextField genderField;
    @FXML private TextField departmentField;
    @FXML private TextField roomField;

    // ===== Table =====
    @FXML private TableView<Student> studentTable;
    @FXML private TableColumn<Student, String> colStudentId;
    @FXML private TableColumn<Student, String> colName;
    @FXML private TableColumn<Student, String> colGender;
    @FXML private TableColumn<Student, String> colDepartment;
    @FXML private TableColumn<Student, String> colRoom;

    private final ObservableList<Student> students = FXCollections.observableArrayList();

    // ===== Initialize =====
    @FXML
    public void initialize() {
        colStudentId.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        // Matches getFullName() in Student.java
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colGender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        colDepartment.setCellValueFactory(new PropertyValueFactory<>("department"));
        colRoom.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));

        loadStudents();

        // Listener: Click row -> Fill form
        studentTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSel, newSel) -> {
                    if (newSel != null) {
                        studentIdField.setText(newSel.getStudentId());
                        nameField.setText(newSel.getFullName());
                        genderField.setText(newSel.getGender());
                        departmentField.setText(newSel.getDepartment());

                        if (newSel.getRoomNumber() != null) {
                            roomField.setText(newSel.getRoomNumber());
                        } else {
                            roomField.clear();
                        }
                    }
                }
        );
    }

    // ===== Validation Logic (Blocks & Gender) =====
    private boolean checkAssignmentRules(String roomNumber, String gender) {
        // If no room is assigned, we don't need to check rules
        if (roomNumber == null || roomNumber.trim().isEmpty()) {
            return true;
        }

        // 1. Check Block Restrictions
        // UPDATED: Changed column name from 'block_number' to 'block'
        String blockSql = "SELECT block FROM rooms WHERE room_number = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(blockSql)) {

            ps.setString(1, roomNumber);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int block = rs.getInt("block"); // UPDATED here too

                // Rule: Block 1 = Male Only
                if (block == 1 && gender.equalsIgnoreCase("Female")) {
                    showAlert("Restriction Error", "Block 1 is for Male students only.");
                    return false;
                }

                // Rule: Block 2 = Female Only
                if (block == 2 && gender.equalsIgnoreCase("Male")) {
                    showAlert("Restriction Error", "Block 2 is for Female students only.");
                    return false;
                }
            } else {
                showAlert("Error", "Room " + roomNumber + " does not exist.");
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        // 2. Check Mixed Gender in Single Room (Prevent Male & Female in exact same room)
        String genderSql = "SELECT gender FROM students WHERE room_number = ? LIMIT 1";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(genderSql)) {

            ps.setString(1, roomNumber);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String existingGender = rs.getString("gender");
                if (!existingGender.equalsIgnoreCase(gender)) {
                    showAlert("Restriction Error",
                            "Room " + roomNumber + " is already occupied by " + existingGender + "s.\n" +
                                    "Cannot add a " + gender + " student here.");
                    return false;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        return true;
    }

    // ===== Load =====
    private void loadStudents() {
        students.clear();
        String sql = "SELECT * FROM students";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                students.add(new Student(
                        rs.getString("student_id"),
                        rs.getString("full_name"),
                        rs.getString("gender"),
                        rs.getString("department"),
                        rs.getString("room_number")
                ));
            }
            studentTable.setItems(students);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not load students: " + e.getMessage());
        }
    }

    // ===== Add =====
    @FXML
    private void addStudent() {
        if (studentIdField.getText().isEmpty() || nameField.getText().isEmpty()) {
            showAlert("Validation Error", "Student ID and Name are required.");
            return;
        }

        String inputRoom = roomField.getText();
        String inputGender = genderField.getText();

        // Check Rules
        if (!checkAssignmentRules(inputRoom, inputGender)) {
            return;
        }

        String sql = "INSERT INTO students (student_id, full_name, gender, department, room_number) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentIdField.getText());
            ps.setString(2, nameField.getText());
            ps.setString(3, inputGender);
            ps.setString(4, departmentField.getText());

            if (inputRoom.isEmpty()) ps.setObject(5, null);
            else ps.setString(5, inputRoom);

            ps.executeUpdate();
            loadStudents();
            clearFields();
            showAlert("Success", "Student added successfully.");

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Add failed: " + e.getMessage());
        }
    }

    // ===== Update =====
    @FXML
    private void updateStudent() {
        Student s = studentTable.getSelectionModel().getSelectedItem();
        if (s == null) {
            showAlert("Selection Error", "Please select a student to update.");
            return;
        }

        String inputRoom = roomField.getText();
        String inputGender = genderField.getText();

        // Check Rules
        if (!checkAssignmentRules(inputRoom, inputGender)) {
            return;
        }

        String sql = "UPDATE students SET full_name=?, gender=?, department=?, room_number=? WHERE student_id=?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nameField.getText());
            ps.setString(2, inputGender);
            ps.setString(3, departmentField.getText());

            if (inputRoom.isEmpty()) ps.setObject(4, null);
            else ps.setString(4, inputRoom);

            ps.setString(5, s.getStudentId());

            ps.executeUpdate();
            loadStudents();
            clearFields();
            showAlert("Success", "Student updated successfully.");

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Update failed: " + e.getMessage());
        }
    }

    // ===== Delete =====
    @FXML
    private void deleteStudent() {
        Student s = studentTable.getSelectionModel().getSelectedItem();
        if (s == null) {
            showAlert("Selection Error", "Please select a student to delete.");
            return;
        }

        String sql = "DELETE FROM students WHERE student_id=?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, s.getStudentId());
            ps.executeUpdate();
            loadStudents();
            clearFields();
            showAlert("Success", "Student deleted.");

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Delete failed: " + e.getMessage());
        }
    }

    // ===== Clear =====
    @FXML
    private void clearFields() {
        studentIdField.clear();
        nameField.clear();
        genderField.clear();
        departmentField.clear();
        roomField.clear();
        studentTable.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}