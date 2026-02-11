package com.dms.utils;

public class UserSession {

    // 1. Static instance variable (The only copy of this object)
    private static UserSession instance;

    // 2. Instance variables (Data belongs to the object, not the class)
    private String username;
    private String role;

    // 3. Private constructor: Prevents code from doing "new UserSession()"
    private UserSession() {}

    // 4. Public access point: This is how controllers access the session
    public static UserSession getInstance() {
        if (instance == null) {
            instance = new UserSession();
        }
        return instance;
    }

    // 5. Method to set data (Call this in your LoginController)
    public void login(String username, String role) {
        this.username = username;
        this.role = role;
    }

    // 6. Getters (Used by Home, Dashboard, etc.)
    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    // 7. Method to clear data (Call this on Logout)
    public void cleanUserSession() {
        this.username = null;
        this.role = null;
    }
}