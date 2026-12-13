package edu.univ.erp.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    public static Connection getErpConnection() throws SQLException {
        return connect("univ_erp");
    }

    public static Connection getAuthConnection() throws SQLException {
        return connect("users_auth");
    }

    private static Connection connect(String schema) throws SQLException {
        String user = System.getenv("ERP_DB_USER");
        String password = System.getenv("ERP_DB_PASSWORD");
        if (user == null || user.isBlank() || password == null) {
            throw new SQLException("Set ERP_DB_USER and ERP_DB_PASSWORD before starting UniversityERP.");
        }
        String host = System.getenv().getOrDefault("ERP_DB_HOST", "localhost");
        String port = System.getenv().getOrDefault("ERP_DB_PORT", "3306");
        return DriverManager.getConnection("jdbc:mysql://" + host + ":" + port + "/" + schema, user, password);
    }
}
