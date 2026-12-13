package edu.univ.erp;

import edu.univ.erp.data.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;

public class TestConnection {
    public static void main(String[] args) throws SQLException {
        try (Connection auth = DatabaseConnection.getAuthConnection()) {
            System.out.println("Auth DB Connected Successfully!");
        }
        try (Connection erp = DatabaseConnection.getErpConnection()) {
            System.out.println("ERP DB Connected Successfully!");
        }
    }
}
