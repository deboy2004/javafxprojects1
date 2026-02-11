# Dormitory Management System
JavaFX Dormitory Management System for Hawassa University

## Project Description
A comprehensive dormitory management system built with JavaFX for managing student accommodations, room assignments, and dormitory operations at Hawassa University. This system provides role-based access control for Admins, Proctors, and Students, featuring a modern UI with real-time data management, room allocation tracking, and student information management. The application demonstrates advanced JavaFX concepts including FXML-based UI design, CSS styling, database integration with SQLite, and MVC architecture pattern.

## ✨ Features

### Modern UI
- Clean and intuitive interface with custom CSS styling
- Responsive layouts using BorderPane, VBox, HBox, and GridPane
- Role-based dashboard with dynamic content loading
- Custom styled login screen with role selection

### Core Functionality
- **Student Management**: Add, update, delete, and view student records
- **Room Allocation**: Assign students to rooms with gender-based block restrictions
- **Dormitory Members**: Track and manage dormitory occupants
- **User Authentication**: Secure login system with role-based access control
- **Dashboard Analytics**: Real-time statistics and overview of dormitory operations
- **Data Persistence**: SQLite database for reliable data storage

### JavaFX Concepts Demonstrated

#### Chapter 3: JavaFX GUI ✅
- **Layouts**: VBox, HBox, BorderPane, GridPane, StackPane, FlowPane
- **Controls**: TextField, PasswordField, Button, TableView, ComboBox, Label, TextArea
- **Event Handling**: @FXML annotations, setOnAction, event listeners
- **Properties & Bindings**: ObservableList, TableColumn bindings, property listeners
- **CSS Styling**: Custom gradients, hover effects, focus states, drop shadows
- **Scene Management**: Dynamic scene switching, modal dialogs, custom alerts
- **TableView**: Cell value factories, selection models, data binding

#### Chapter 4: Streams & File I/O ✅
- **Database I/O**: SQLite JDBC for persistent data storage
- **Java Streams API**: filter(), map(), collect() for data processing
- **PreparedStatement**: Secure database queries with parameterized statements
- **ResultSet Processing**: Efficient data retrieval and object mapping
- **Connection Management**: Try-with-resources for proper resource handling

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
- **JavaFX 25**: Modern UI framework
- **Maven**: Dependency management and build tool
- **SQLite**: Lightweight embedded database
- **JDBC**: Database connectivity
- **FXML**: Declarative UI design
- **CSS**: Custom styling

## 🚀 Quick Start (IntelliJ IDEA)

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd "DMS project (3)git/DMS project/DormitoryManagementSys"
   ```

2. **Open in IntelliJ IDEA**
   - File → Open → Select `DormitoryManagementSys` folder
   - IntelliJ will auto-detect Maven project and download dependencies

3. **Configure JavaFX**
   - Ensure JDK 17+ is installed
   - Maven will handle JavaFX dependencies automatically

4. **Run the Application**
   - Navigate to `src/main/java/com/dms/Main.java`
   - Right-click → Run 'Main.main()'
   - Or use Maven: Run → Edit Configurations → Add Maven → Command: `javafx:run`

## Alternative: Maven Command Line

```bash
cd "DMS project/DormitoryManagementSys"
mvn clean javafx:run
```

## 🧪 Testing Features

1. **Admin Testing**: Login as `MS` / `admin123`
   - Access all features: Students, Rooms, Dormitory Members
   - Add/Update/Delete student records
   - View dashboard statistics

2. **Proctor Testing**: Login as `abebech` / `my123`
   - View rooms and dormitory members
   - Limited access (cannot manage students)

3. **Student Testing**: Login as `betel tefra` / `2715/16`
   - View personal room information
   - Read-only access to home page

## 🎨 Modern Features

- **Role-Based Access Control**: Different permissions for Admin, Proctor, and Student
- **Gender-Based Room Allocation**: Block 1 (Male only), Block 2 (Female only)
- **Real-Time Validation**: Prevents mixed-gender room assignments
- **Session Management**: Secure user session handling with UserSession singleton
- **Dynamic UI Updates**: Content area updates without full scene reload
- **Responsive Design**: Clean, modern interface with custom CSS

## 🐛 Troubleshooting

**Issue**: "No suitable driver found for jdbc:sqlite"
- **Solution**: Run via Maven (`mvn javafx:run`) to include SQLite JDBC driver

**Issue**: JavaFX runtime components missing
- **Solution**: Ensure JavaFX dependencies in pom.xml are correct and Maven has downloaded them

**Issue**: Database not found
- **Solution**: Check `Database.java` for correct path to `DMS.db`

**Issue**: Login fails
- **Solution**: Verify credentials from Login Credentials section below

## 🎯 Key Highlights

- ✅ **MVC Architecture**: Separation of concerns with Models, Views (FXML), and Controllers
- ✅ **Database Integration**: Full CRUD operations with SQLite
- ✅ **Security**: Role-based authentication and authorization
- ✅ **Data Validation**: Input validation and business rule enforcement
- ✅ **Modern UI/UX**: Custom CSS styling with professional design
- ✅ **Scalable Design**: Easy to extend with new features and roles

## 🎓 Course Alignment

This project demonstrates all required concepts from:

- **Chapter 3: JavaFX GUI** - Layouts, Controls, Events, Properties, CSS, Scene Management
- **Chapter 4: Streams and File I/O** - Database I/O, JDBC, Stream API, Resource Management

Perfect for university coursework, portfolio projects, or learning JavaFX development.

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

---

## 📝 License

This project is developed for educational purposes at Hawassa University.

## 👥 Contributors

Developed by students of Hawassa University for the Dormitory Management System project.

---

**Made with ❤️ using JavaFX**
