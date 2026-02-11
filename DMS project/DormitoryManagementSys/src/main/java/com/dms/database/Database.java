package com.dms.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {

    private static final String URL = "jdbc:sqlite:C:\\Users\\lieli\\OneDrive\\Desktop\\DMS project\\DormitoryManagementSys\\src\\main\\java\\com\\dms\\database\\DMS.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }
}
