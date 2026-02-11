package com.dms.controllers;

import com.dms.database.Database;
import com.dms.models.Room;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class RoomsController {

    @FXML private TextField roomField;
    @FXML private TextField capacityField;
    @FXML private TextField occupiedField;

    @FXML private TableView<Room> roomTable;
    @FXML private TableColumn<Room, String> colRoom;
    @FXML private TableColumn<Room, Integer> colCapacity;
    @FXML private TableColumn<Room, Integer> colOccupied;

    private final ObservableList<Room> rooms = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colRoom.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colCapacity.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        colOccupied.setCellValueFactory(new PropertyValueFactory<>("occupied"));

        loadRooms();

        // --- FIX 1: Add a listener to populate text fields when a row is clicked ---
        roomTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                roomField.setText(newSelection.getRoomNumber());
                capacityField.setText(String.valueOf(newSelection.getCapacity()));
                occupiedField.setText(String.valueOf(newSelection.getOccupied()));
            }
        });
    }

    private void loadRooms() {
        rooms.clear();
        String sql = "SELECT * FROM rooms";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rooms.add(new Room(
                        rs.getString("room_number"),
                        rs.getInt("capacity"),
                        rs.getInt("occupied")
                ));
            }
            roomTable.setItems(rooms);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Could not load data: " + e.getMessage());
        }
    }

    // --- FIX 2: Make methods public (safer for FXML) ---
    @FXML
    public void addRoom() {
        // --- FIX 3: Check for empty fields before parsing ---
        if (roomField.getText().isEmpty() || capacityField.getText().isEmpty()) {
            showAlert("Validation Error", "Please fill in all fields");
            return;
        }

        String sql = "INSERT INTO rooms(room_number, capacity, occupied) VALUES(?,?,?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, roomField.getText());
            // This will crash if user types "abc". The try-catch handles it, but user needs to know.
            ps.setInt(2, Integer.parseInt(capacityField.getText()));
            // Default occupied to 0 if empty
            String occText = occupiedField.getText().isEmpty() ? "0" : occupiedField.getText();
            ps.setInt(3, Integer.parseInt(occText));

            ps.executeUpdate();
            loadRooms();
            clearFields();
            showAlert("Success", "Room added successfully");

        } catch (NumberFormatException e) {
            showAlert("Input Error", "Capacity and Occupied must be numbers.");
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Database Error", "Error adding room: " + e.getMessage());
        }
    }

    @FXML
    public void updateRoom() {
        Room r = roomTable.getSelectionModel().getSelectedItem();

        // --- FIX 4: Show alert if nothing selected ---
        if (r == null) {
            showAlert("Selection Error", "Please select a room to update");
            return;
        }

        String sql = "UPDATE rooms SET capacity=?, occupied=? WHERE room_number=?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, Integer.parseInt(capacityField.getText()));
            ps.setInt(2, Integer.parseInt(occupiedField.getText()));
            // IMPORTANT: We use r.getRoomNumber() (the original ID) not the text field
            // because you usually don't update the Primary Key
            ps.setString(3, r.getRoomNumber());

            ps.executeUpdate();
            loadRooms();
            clearFields();
            showAlert("Success", "Room updated");

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Update failed: " + e.getMessage());
        }
    }

    @FXML
    public void deleteRoom() {
        Room r = roomTable.getSelectionModel().getSelectedItem();

        if (r == null) {
            showAlert("Selection Error", "Please select a room to delete");
            return;
        }

        String sql = "DELETE FROM rooms WHERE room_number=?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, r.getRoomNumber());
            ps.executeUpdate();
            loadRooms();
            clearFields();
            showAlert("Success", "Room deleted");

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Delete failed: " + e.getMessage());
        }
    }

    @FXML
    public void clearFields() {
        roomField.clear();
        capacityField.clear();
        occupiedField.clear();
        // Also clear selection so user doesn't accidentally update the wrong row
        roomTable.getSelectionModel().clearSelection();
    }

    // Helper method to show popups
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}