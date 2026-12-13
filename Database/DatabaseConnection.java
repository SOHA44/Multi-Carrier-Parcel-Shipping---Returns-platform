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
            sender_address TEXT NOT NULL,
            receiver_name TEXT NOT NULL,
            receiver_address TEXT NOT NULL,
            receiver_phone TEXT NOT NULL,
            carrier TEXT NOT NULL,
            tracking_number TEXT NOT NULL UNIQUE,
            weight REAL NOT NULL,
            shipping_cost REAL NOT NULL,
            status TEXT NOT NULL,
            created_at TEXT NOT NULL
        )
        """;
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(sql);
            statement.execute(pickups);
            statement.execute(pickupAudit);
            statement.execute(dispatches);
            statement.execute(shipments);

            System.out.println("Database initialized successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }



    }
}