package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    private static final String DATABASE_URL =
        "jdbc:mysql://localhost:3306/scholars_home";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String username = System.getenv("SCHOLARSHOME_DB_USER");
        String password = System.getenv("SCHOLARSHOME_DB_PASSWORD");
        if (username == null || username.trim().isEmpty()) {
            throw new SQLException("Set the SCHOLARSHOME_DB_USER environment variable.");
        }
        return DriverManager.getConnection(
            DATABASE_URL,
            username.trim(),
            password == null ? "" : password
        );
    }
}
