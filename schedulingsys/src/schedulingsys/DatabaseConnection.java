/*
 * Database Connection Utility
 * Provides a reusable MySQL connection for the Scheduling System.
 */
package schedulingsys;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author ULYSSES
 */
public class DatabaseConnection {

    private static final String DB_URL = "jdbc:mysql://localhost:3307/schedulingsys";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "root";

    /**
     * Returns a new connection to the schedulingsys_db database.
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}
