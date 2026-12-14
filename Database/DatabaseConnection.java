
package Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;

public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:Multi-Carrier-Parcel-Shipping-Returns.db";

    private static DatabaseConnection instance;

    private DatabaseConnection() {
    }

    public static synchronized DatabaseConnection getInstance() {

        if (instance == null) {
            instance = new DatabaseConnection();
        }

        return instance;
    }

    // Open database connection
    public Connection getConnection() throws SQLException {

        Connection connection = DriverManager.getConnection(URL);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }

        return connection;
    }

    // Check if a column already exists
    private boolean columnExists(
            Connection connection,
            String tableName,
            String columnName
    ) throws SQLException {

        String sql = "PRAGMA table_info(" + tableName + ")";

        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {

                if (columnName.equalsIgnoreCase(
                        resultSet.getString("name"))) {
                    return true;
                }
            }
        }

        return false;
    }

    // Add missing columns without deleting existing data
    private void addColumnIfNotExists(Connection connection, String tableName, String columnName, String columnDefinition)
            throws SQLException {
        if (!columnExists(connection, tableName, columnName)) {
            String sql = "ALTER TABLE " + tableName
                    + " ADD COLUMN " + columnName
                    + " " + columnDefinition;

            try (Statement statement = connection.createStatement()) {
                statement.execute(sql);
            }

            System.out.println("Added column: " + tableName + "." + columnName);
        }
    }

    // Create tables
    public void initializeDatabase() {
        String users = """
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
                    status TEXT NOT NULL,
                    user_id INTEGER,
                    tracking_number TEXT,
                    FOREIGN KEY (user_id) REFERENCES users(id)
                        ON DELETE SET NULL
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

        // Store every shipment status update
        String trackingHistory = """
                CREATE TABLE IF NOT EXISTS tracking_history (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    shipment_id INTEGER NOT NULL,
                    status TEXT NOT NULL,
                    location TEXT,
                    description TEXT,
                    event_time TEXT NOT NULL,

                    FOREIGN KEY (shipment_id) REFERENCES shipments(id)
                        ON DELETE CASCADE
                )
                """;

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(users);
            statement.execute(pickups);
            statement.execute(pickupAudit);
            statement.execute(dispatches);
            statement.execute(shipments);
            statement.execute(notifications);

            // Migration for existing databases
            addColumnIfNotExists(
                    connection,
                    "shipments",
                    "user_id",
                    "INTEGER REFERENCES users(id) ON DELETE SET NULL"
            );

            addColumnIfNotExists(
                    connection,
                    "shipments",
                    "tracking_number",
                    "TEXT"
            );

            // Tracking history
            statement.execute(trackingHistory);

            // Each tracking number must be unique
            statement.execute("""
                    CREATE UNIQUE INDEX IF NOT EXISTS
                    idx_shipments_tracking_number
                    ON shipments(tracking_number)
                    """);

            // Improve notification queries
            statement.execute("""
                    CREATE INDEX IF NOT EXISTS
                    idx_notifications_user
                    ON notifications(user_id)
                    """);

            // Improve tracking history queries
            statement.execute("""
                    CREATE INDEX IF NOT EXISTS
                    idx_tracking_history_shipment
                    ON tracking_history(shipment_id)
                    """);

            System.out.println("Database initialized successfully!");

            System.out.println(
                    "Database path: " +
                            new java.io.File(
                                    "Multi-Carrier-Parcel-Shipping-Returns.db"
                            ).getAbsolutePath()
            );

        } catch (SQLException e) {

            System.err.println("Database initialization failed!");
            e.printStackTrace();
        }
    }
}
