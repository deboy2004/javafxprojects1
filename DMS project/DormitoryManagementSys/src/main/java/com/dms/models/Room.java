package com.dms.models;

public class Room {

    private String roomNumber;
    private int capacity;
    private int occupied;

    public Room(String roomNumber, int capacity, int occupied) {
        this.roomNumber = roomNumber;
        this.capacity = capacity;
        this.occupied = occupied;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getOccupied() {
        return occupied;
    }
}
