package com.dms.controllers;

import com.dms.database.Database;
import com.dms.models.Student;
import com.dms.models.Room;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DormMembersController {

    @FXML private TextField roomSearchField;

    @FXML private ComboBox<Student> studentBox;
    @FXML private ComboBox<Room> roomBox;

    @FXML private TableView<Student> memberTable;
    @FXML private TableColumn<Student, String> colId;
    @FXML private TableColumn<Student, String> colName;
    @FXML private TableColumn<Student, String> colGender;
    @FXML private TableColumn<Student, String> colDepartment;

    private final ObservableList<Student> members = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // 1. Setup Table Columns
        colId.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        // IMPORTANT: matches getFullName() in Student.java
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colGender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        colDepartment.setCellValueFactory(new PropertyValueFactory<>("department"));

        // 2. Fix "Select Student" Dropdown Display
        // This is what makes the name appear instead of memory addresses
        studentBox.setConverter(new StringConverter<Student>() {
            @Override
            public String toString(Student s) {
                if (s == null) return null;
                return s.getFullName() + " (" + s.getStudentId() + ")";
            }

            @Override
            public Student fromString(String string) {
                return null;
            }
        });

        // 3. Fix "Select Room" Dropdown Display
        roomBox.setConverter(new StringConverter<Room>() {
            @Override
            public String toString(Room r) {
                if (r == null) return null;
                return "Room " + r.getRoomNumber() + " (" + r.getOccupied() + "/" + r.getCapacity() + ")";
            }

            @Override
            public Room fromString(String string) {
                return null;
            }
        });

        loadStudents();
        loadRooms();
    }

    private void loadStudents() {
        studentBox.getItems().clear();

        // Query unassigned students
        String sql = "SELECT * FROM students WHERE room_number IS NULL";

        try (Connection conn = Database.getConnection();
             ResultSet rs = conn.createStatement().executeQuery(sql)) {

            while (rs.next()) {
                studentBox.getItems().add(new Student(
                        rs.getString("student_id"),
                        rs.getString("full_name"), // Using "full_name" as you confirmed
                        rs.getString("gender"),
                        rs.getString("department"),
                        null
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Could not load students: " + e.getMessage());
        }
    }

    private void loadRooms() {
        roomBox.getItems().clear();

        // Query rooms with space available
        String sql = "SELECT * FROM rooms WHERE occupied < capacity";

        try (Connection conn = Database.getConnection();
             ResultSet rs = conn.createStatement().executeQuery(sql)) {

            while (rs.next()) {
                roomBox.getItems().add(new Room(
                        rs.getString("room_number"),
                        rs.getInt("capacity"),
                        rs.getInt("occupied")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Could not load rooms: " + e.getMessage());
        }
    }

    @FXML
    private void assignStudent() {
        Student s = studentBox.getValue();
        Room r = roomBox.getValue();

        if (s == null || r == null) {
            showAlert("Selection Error", "Please select both a Student and a Room.");
            return;
        }

        try (Connection conn = Database.getConnection()) {

            // 1. Assign Room
            PreparedStatement ps1 = conn.prepareStatement(
                    "UPDATE students SET room_number=? WHERE student_id=?");
            ps1.setString(1, r.getRoomNumber());
            ps1.setString(2, s.getStudentId());
            ps1.executeUpdate();

            // 2. Increase Occupancy
            PreparedStatement ps2 = conn.prepareStatement(
                    "UPDATE rooms SET occupied=occupied+1 WHERE room_number=?");
            ps2.setString(1, r.getRoomNumber());
            ps2.executeUpdate();

            showAlert("Success", "Assigned " + s.getFullName() + " to " + r.getRoomNumber());

            // 3. Refresh Lists
            studentBox.getItems().remove(s);
            studentBox.getSelectionModel().clearSelection();
            loadRooms();

            if (roomSearchField.getText().equals(r.getRoomNumber())) {
                loadMembers();
            }

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Database Error", "Assignment failed: " + e.getMessage());
        }
    }

    @FXML
    private void loadMembers() {
        members.clear();
        String room = roomSearchField.getText();

        if (room == null || room.trim().isEmpty()) {
            showAlert("Input Error", "Please enter a Room Number.");
            return;
        }

        String sql = "SELECT * FROM students WHERE room_number=?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, room);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                members.add(new Student(
                        rs.getString("student_id"),
                        rs.getString("full_name"), // Using "full_name"
                        rs.getString("gender"),
                        rs.getString("department"),
                        room
                ));
            }

            memberTable.setItems(members);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Could not load members: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}