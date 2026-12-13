package edu.univ.erp.service;

import edu.univ.erp.access.AccessControl;
import edu.univ.erp.access.MaintenanceChecker;
import edu.univ.erp.auth.PasswordHasher;
import edu.univ.erp.data.ErpTransaction;
import edu.univ.erp.data.InstructorOps;
import edu.univ.erp.data.StudentOps;
import edu.univ.erp.domain.Instructor;
import edu.univ.erp.domain.Student;
import edu.univ.erp.util.MessageUtil;
import java.sql.*;

public class UserService {

    private StudentOps studentOps = new StudentOps();
    private InstructorOps instructorOps = new InstructorOps();

    public boolean addStudent(Student student, String username, String password) {
        if (!AccessControl.requireAdmin()) return false;
        if (!MaintenanceChecker.canWrite()) return false;

        try {
            ErpTransaction.run(conn -> {
                int id = createAuthUser(conn, username, password, "Student");
                studentOps.addStudent(conn, id, student);
                student.setUserID(id);
            });
            MessageUtil.success("Student added successfully!");
            return true;
        } catch (SQLException e) {
            MessageUtil.error("Error adding student: " + e.getMessage());
            return false;
        }
    }

    public boolean addInstructor(Instructor instructor, String username, String password) {
        if (!AccessControl.requireAdmin()) return false;
        if (!MaintenanceChecker.canWrite()) return false;

        try {
            ErpTransaction.run(conn -> {
                int id = createAuthUser(conn, username, password, "Instructor");
                instructorOps.addInstructor(conn, id, instructor);
                instructor.setUserId(id);
            });
            MessageUtil.success("Instructor added successfully!");
            return true;
        } catch (SQLException e) {
            MessageUtil.error("Error adding instructor: " + e.getMessage());
            return false;
        }
    }

    private int createAuthUser(Connection conn, String username, String password, String role) throws SQLException {
        String hashedPassword = PasswordHasher.hash(password);
        String sql = "INSERT INTO users_auth.users (username, password_hash, role) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, username);
            stmt.setString(2, hashedPassword);
            stmt.setString(3, role);
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
                throw new SQLException("No user ID returned.");
            }
        }
    }
}
