package com.dms.models;

public class Student {
    private String studentId;
    private String fullName; // "fullName" matches PropertyValueFactory
    private String gender;
    private String department;
    private String roomNumber;

    public Student(String studentId, String fullName, String gender, String department, String roomNumber) {
        this.studentId = studentId;
        this.fullName = fullName;
        this.gender = gender;
        this.department = department;
        this.roomNumber = roomNumber;
    }

    public String getStudentId() { return studentId; }

    // IMPORTANT: This must be getFullName()
    public String getFullName() { return fullName; }

    public String getGender() { return gender; }
    public String getDepartment() { return department; }
    public String getRoomNumber() { return roomNumber; }
}