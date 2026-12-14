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

    // Create tables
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

        String pickups = """
                CREATE TABLE IF NOT EXISTS pickups (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    shipment_id INTEGER NOT NULL,
                    address TEXT NOT NULL,
                    pickup_time TEXT NOT NULL,
                    status TEXT NOT NULL
                )
                """;

        String pickupAudit = """
                CREATE TABLE IF NOT EXISTS pickup_audit (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    pickup_id INTEGER NOT NULL,
                    action TEXT NOT NULL,
                    action_time TEXT NOT NULL,
                    performed_by TEXT NOT NULL
                )
                """;

        String dispatches = """
                CREATE TABLE IF NOT EXISTS dispatches (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    pickup_id INTEGER NOT NULL UNIQUE,
                    staff_id INTEGER NOT NULL,
                    staff_name TEXT NOT NULL,
                    assigned_time TEXT NOT NULL
                )
                """;
        String shipments = """
        CREATE TABLE IF NOT EXISTS shipments (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            sender_name TEXT NOT NULL,
            receiver_name TEXT NOT NULL,
            delivery_address TEXT NOT NULL,
            weight REAL NOT NULL,
            distance REAL NOT NULL,
            description TEXT,
            delivery_date TEXT NOT NULL,
            status TEXT NOT NULL
        )
        """;

        String notifications = """
        CREATE TABLE IF NOT EXISTS notifications (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            user_id INTEGER NOT NULL,
            tracking_number TEXT,
            title TEXT NOT NULL,
            message TEXT NOT NULL,
            type TEXT NOT NULL,
            created_at TEXT NOT NULL,
            is_read INTEGER NOT NULL DEFAULT 0,

            FOREIGN KEY (user_id) REFERENCES users(id)
                ON DELETE CASCADE
        )
        """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(sql);
            statement.execute(pickups);
            statement.execute(pickupAudit);
            statement.execute(dispatches);
            statement.execute(shipments);
            statement.execute(notifications);

            System.out.println("Database initialized successfully!");
            System.out.println("Database path: " +
                    new java.io.File("Multi-Carrier-Parcel-Shipping-Returns.db")
                            .getAbsolutePath());

        } catch (SQLException e) {
            e.printStackTrace();
        }



    }
}