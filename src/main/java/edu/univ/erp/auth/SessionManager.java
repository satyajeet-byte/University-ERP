package edu.univ.erp.auth;

public class SessionManager {

    private static int userId = -1;
    private static String username = null;
    private static String role = null;

    public static void startSession(int uid, String user, String roleName) {
        userId = uid;
        username = user;
        role = roleName;
    }

    public static void clear() {
        userId = -1;
        username = null;
        role = null;
    }

    public static void setUserId(int userId) {
        SessionManager.userId = userId;
    }

    public static void setUsername(String username) {
        SessionManager.username = username;
    }

    public static void setRole(String role) {
        SessionManager.role = role;
    }

    public static int getUserId() {
        return userId;
    }

    public static String getUsername() {
        return username;
    }

    public static String getRole() {
        return role;
    }
}
