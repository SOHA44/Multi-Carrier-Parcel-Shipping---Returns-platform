package Database;

import Users.AuthService;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:Multi-Carrier-Parcel-Shipping-Returns.db";

    // Singleton instance
    private static DatabaseConnection instance;

    // Private constructor
    private DatabaseConnection() {
    }

    // Get the only instance
    public static synchronized DatabaseConnection getInstance() {

        if (instance == null) {
            instance = new DatabaseConnection();
        }

        return instance;
    }

    // Open database connection
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // Create users table
    public void initializeDatabase() {

        String sql = """
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    full_name TEXT NOT NULL,
                    email TEXT NOT NULL UNIQUE,
                    password_hash TEXT NOT NULL,
                    role TEXT NOT NULL
                )
                """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(sql);

            System.out.println("Database initialized successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }



    }
}