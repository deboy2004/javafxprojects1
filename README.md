# Dormitory Management System
JavaFX Dormitory Management System for Hawassa University

## Description
A comprehensive dormitory management system built with JavaFX for managing student accommodations, room assignments, and dormitory operations at Hawassa University.

## Features
- Student registration and management
- Room allocation and tracking
- Dormitory member management
- User authentication system
- Dashboard with analytics

## Project Structure
```
DMS project/
└── DormitoryManagementSys/
    ├── src/
    │   ├── main/
    │   │   ├── java/com/dms/
    │   │   │   ├── controllers/
    │   │   │   ├── database/
    │   │   │   ├── models/
    │   │   │   ├── services/
    │   │   │   ├── utils/
    │   │   │   └── Main.java
    │   │   └── resources/
    │   │       ├── css/
    │   │       ├── fxml/
    │   │       └── images/
    │   └── test/
    └── pom.xml
```

## Technologies
- JavaFX
- Maven
- MySQL/Database

## Login Credentials
The system supports three user roles:
- **Admin**: Full access to all features
- **Proctor**: Can view rooms and manage dormitory members
- **Student**: Can only view their own room information

### Admin Login
- **Username:** MS | **Password:** admin123 | **Role:** Admin
- **Username:** MR.muluwork | **Password:** password123 | **Role:** Admin

### Proctor Login
- **Username:** abebech | **Password:** my123 | **Role:** Proctor

### Student Login (Sample)
Students login using their Full Name and Student ID:
- **Full Name:** betel tefra | **Student ID:** 2715/16 | **Role:** Student
- **Full Name:** maria bruk | **Student ID:** 2782/16 | **Role:** Student
- **Full Name:** kalkidan taye | **Student ID:** 2532/16 | **Role:** Student

**Note:** 
- For Admin/Proctor: Enter username in Username field, password in Password field
- For Students: Enter Full Name in Username field, Student ID in Password field

## Setup
1. Clone the repository
2. Configure database connection
3. Run with Maven: `mvn javafx:run`
4. Login with provided credentials
