package edu.univ.erp.access;

import edu.univ.erp.auth.SessionManager;
import edu.univ.erp.util.MessageUtil;

public class AccessControl {

    public static boolean isAdmin() {
        return "Admin".equals(SessionManager.getRole());
    }

    public static boolean isStudent() {
        return "Student".equals(SessionManager.getRole());
    }

    public static boolean isInstructor() {
        return "Instructor".equals(SessionManager.getRole());
    }

    public static boolean requireAdmin() {
        if (!isAdmin()) {
            MessageUtil.error("Not allowed. Admin only.");
            return false;
        }
        return true;
    }

    public static boolean requireStudent() {
        if (!isStudent()) {
            MessageUtil.error("Not allowed. Student only.");
            return false;
        }
        return true;
    }

    public static boolean requireInstructor() {
        if (!isInstructor()) {
            MessageUtil.error("Not allowed. Instructor only.");
            return false;
        }
        return true;
    }
}
