package com.dms.controllers;

import com.dms.database.Database;
import com.dms.models.Student;
import com.dms.utils.UserSession;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class HomeController {

    // UI Elements
    @FXML private ImageView backgroundImage; // Linked to the image in FXML
    @FXML private Label welcomeLabel;
    @FXML private Label dateLabel;

    // Admin Section
    @FXML private FlowPane adminSection;
    @FXML private Label lblTotalStudents;
    @FXML private Label lblTotalRooms;
    @FXML private Label lblAvailableBeds;

    // Student Section
    @FXML private VBox studentSection;
    @FXML private Label lblMyRoom;
    @FXML private TableView<Student> roommateTable;
    @FXML private TableColumn<Student, String> colMateName;
    @FXML private TableColumn<Student, String> colMateDep;

    @FXML
    public void initialize() {
        // 1. MAKE BACKGROUND IMAGE RESPONSIVE (Stretch to fill screen)
        if (backgroundImage != null) {
            // Bind the image width/height to the parent container (the StackPane)
            backgroundImage.fitWidthProperty().bind(((Pane) backgroundImage.getParent()).widthProperty());
            backgroundImage.fitHeightProperty().bind(((Pane) backgroundImage.getParent()).heightProperty());
        }

        // 2. Set Date
        dateLabel.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy")));

        // 3. Get User Info
        String username = UserSession.getInstance().getUsername();
        String role = UserSession.getInstance().getRole();

        // Handle nulls just in case running without login for testing
        if (username == null) username = "User";
        if (role == null) role = "Guest";

        welcomeLabel.setText("Hello, " + username + " (" + role + ")");

        // 4. Toggle Sections based on Role
        if ("Student".equalsIgnoreCase(role)) {
            // Show Student View
            adminSection.setVisible(false);
            adminSection.setManaged(false);

            studentSection.setVisible(true);
            studentSection.setManaged(true);

            setupStudentView();
            loadStudentData(username); // Username is the Student ID
        } else {
            // Show Admin View
            studentSection.setVisible(false);
            studentSection.setManaged(false);

            adminSection.setVisible(true);
            adminSection.setManaged(true);

            loadAdminStats();
        }
    }

    // ================= ADMIN LOGIC =================
    private void loadAdminStats() {
        try (Connection conn = Database.getConnection()) {

            // Total Students
            ResultSet rs1 = conn.createStatement().executeQuery("SELECT COUNT(*) FROM students");
            if (rs1.next()) lblTotalStudents.setText(String.valueOf(rs1.getInt(1)));

            // Total Rooms
            ResultSet rs2 = conn.createStatement().executeQuery("SELECT COUNT(*) FROM rooms");
            if (rs2.next()) lblTotalRooms.setText(String.valueOf(rs2.getInt(1)));

            // Available Beds (Capacity - Occupied)
            ResultSet rs3 = conn.createStatement().executeQuery(
                    "SELECT SUM(capacity) - SUM(occupied) FROM rooms"
            );
            if (rs3.next()) lblAvailableBeds.setText(String.valueOf(rs3.getInt(1)));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= STUDENT LOGIC =================
    private void setupStudentView() {
        // Ensure "fullName" matches the Student.java getter: getFullName()
        colMateName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colMateDep.setCellValueFactory(new PropertyValueFactory<>("department"));
    }

    private void loadStudentData(String studentId) {
        String myRoom = null;

        try (Connection conn = Database.getConnection()) {
            // 1. Find My Room
            String sqlRoom = "SELECT room_number FROM students WHERE student_id = ?";
            PreparedStatement ps = conn.prepareStatement(sqlRoom);
            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                myRoom = rs.getString("room_number");
            }

            // Update Label & Load Roommates
            if (myRoom != null && !myRoom.isEmpty()) {
                lblMyRoom.setText("Room " + myRoom);
                loadRoommates(conn, myRoom, studentId);
            } else {
                lblMyRoom.setText("Not Assigned Yet");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadRoommates(Connection conn, String roomNumber, String myId) {
        ObservableList<Student> mates = FXCollections.observableArrayList();
        String sql = "SELECT * FROM students WHERE room_number = ? AND student_id != ?"; // Exclude myself

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, roomNumber);
            ps.setString(2, myId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                mates.add(new Student(
                        rs.getString("student_id"),
                        rs.getString("full_name"),
                        rs.getString("gender"),
                        rs.getString("department"),
                        roomNumber
                ));
            }
            roommateTable.setItems(mates);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}