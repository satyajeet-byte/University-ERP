package edu.univ.erp.data;

import java.sql.Connection;
import java.sql.SQLException;

public final class ErpTransaction {
    private ErpTransaction() {}

    @FunctionalInterface
    public interface Action {
        void execute(Connection connection) throws SQLException;
    }

    public static void run(Action action) throws SQLException {
        try (Connection connection = DatabaseConnection.getErpConnection()) {
            connection.setAutoCommit(false);
            try {
                action.execute(connection);
                connection.commit();
            } catch (SQLException | RuntimeException failure) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackFailure) {
                    failure.addSuppressed(rollbackFailure);
                }
                throw failure;
            }
        }
    }
}
