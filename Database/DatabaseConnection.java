package Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.io.File;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:sqlite:Multi-Carrier-Parcel-Shipping-Returns.db";

    private static final Logger LOGGER =
            Logger.getLogger(DatabaseConnection.class.getName());
    // singleton pattern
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
    private void addColumnIfNotExists(
            Connection connection,
            String tableName,
            String columnName,
            String columnDefinition
    ) throws SQLException {

        if (!columnExists(connection, tableName, columnName)) {

            String sql = "ALTER TABLE " + tableName
                    + " ADD COLUMN " + columnName
                    + " " + columnDefinition;

            try (Statement statement = connection.createStatement()) {
                statement.execute(sql);
            }

            LOGGER.info("Added column: " + tableName + "." + columnName);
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

        String addresses = """
                CREATE TABLE IF NOT EXISTS addresses (
                 id INTEGER PRIMARY KEY AUTOINCREMENT,
                 user_id INTEGER NOT NULL,
                 label TEXT NOT NULL,
                 country TEXT NOT NULL,
                 city TEXT NOT NULL,
                 area TEXT NOT NULL,
                 street TEXT NOT NULL,
                 building TEXT,
                 apartment TEXT,
                 postal_code TEXT,
                 is_default INTEGER NOT NULL DEFAULT 0,

        FOREIGN KEY (user_id) REFERENCES users(id)
            ON DELETE CASCADE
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
            courier_name TEXT,
            cost REAL NOT NULL DEFAULT 0,
            delivery_days INTEGER,
            shipping_type TEXT DEFAULT 'Standard',
            fragile INTEGER NOT NULL DEFAULT 0,
            insurance INTEGER NOT NULL DEFAULT 0,
            service_description TEXT,
            custmoer_id INTEGER,
            customer_email  TEXT,
            FOREIGN KEY (user_id) REFERENCES users(id)
                ON DELETE SET NULL
        )
        """;

        String pickups = """
                CREATE TABLE IF NOT EXISTS pickups (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    shipment_id INTEGER NOT NULL,
                    address TEXT NOT NULL,
                    pickup_time TEXT NOT NULL,
                    status TEXT NOT NULL,
                    FOREIGN KEY (shipment_id) REFERENCES shipments(id)
                        ON DELETE CASCADE
                )
                """;

        String pickupAudit = """
                CREATE TABLE IF NOT EXISTS pickup_audit (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    pickup_id INTEGER,
                    shipment_id INTEGER NOT NULL,
                    action TEXT NOT NULL,
                    action_time TEXT NOT NULL,
                    performed_by TEXT NOT NULL,
                    FOREIGN KEY (pickup_id) REFERENCES pickups(id)
                        ON DELETE CASCADE,
                    FOREIGN KEY (shipment_id) REFERENCES shipments(id)
                        ON DELETE CASCADE
                )
                """;

        String dispatches = """
                CREATE TABLE IF NOT EXISTS dispatches (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    shipment_id INTEGER NOT NULL UNIQUE,
                    staff_id INTEGER NOT NULL,
                    staff_name TEXT NOT NULL,
                    assigned_time TEXT NOT NULL,
                    FOREIGN KEY (shipment_id) REFERENCES shipments(id)
                        ON DELETE CASCADE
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
        String return_requests = """
        CREATE TABLE IF NOT EXISTS return_requests (
        return_id INTEGER PRIMARY KEY AUTOINCREMENT,
        shipment_id INTEGER NOT NULL,
        tracking_number TEXT NOT NULL,
        user_id INTEGER NOT NULL,
        merchant_id INTEGER NOT NULL,
        customer_email TEXT,
        reason TEXT NOT NULL,
        status TEXT NOT NULL DEFAULT 'Pending',
        created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,

        FOREIGN KEY (shipment_id)
            REFERENCES shipments(id)
            ON DELETE CASCADE,

        FOREIGN KEY (user_id)
            REFERENCES users(id)
            ON DELETE CASCADE,

        FOREIGN KEY (merchant_id)
            REFERENCES users(id)
            ON DELETE CASCADE
    )
    """;

        String claims = """
        CREATE TABLE IF NOT EXISTS claims (
        claim_id INTEGER PRIMARY KEY AUTOINCREMENT,
        shipment_id INTEGER NOT NULL,
        tracking_number TEXT NOT NULL,
        customer_id INTEGER NOT NULL,
        merchant_id INTEGER NOT NULL,
        customer_email TEXT,
        problem_type TEXT NOT NULL,
        description TEXT NOT NULL,
        status TEXT NOT NULL DEFAULT 'Pending',
        created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,

        FOREIGN KEY (shipment_id)
            REFERENCES shipments(id)
            ON DELETE CASCADE,

        FOREIGN KEY (customer_id)
            REFERENCES users(id)
            ON DELETE CASCADE,

        FOREIGN KEY (merchant_id)
            REFERENCES users(id)
            ON DELETE CASCADE
    )
    """;
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {


            statement.execute(users);
            statement.execute(addresses);

            statement.execute(shipments);

            // Migrate existing shipments table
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
            addColumnIfNotExists(connection, "shipments", "courier_name", "TEXT");
            addColumnIfNotExists(connection, "shipments", "cost", "REAL NOT NULL DEFAULT 0");
            addColumnIfNotExists(connection,"shipments", "delivery_days",  "INTEGER NOT NULL DEFAULT 0");
            addColumnIfNotExists(
                    connection,
                    "shipments",
                    "shipping_type",
                    "TEXT DEFAULT 'Standard'"
            );

            addColumnIfNotExists(
                    connection,
                    "shipments",
                    "fragile",
                    "INTEGER NOT NULL DEFAULT 0"
            );

            addColumnIfNotExists(
                    connection,
                    "shipments",
                    "insurance",
                    "INTEGER NOT NULL DEFAULT 0"
            );

            addColumnIfNotExists(
                    connection,
                    "shipments",
                    "service_description",
                    "TEXT"
            );
            addColumnIfNotExists(connection,"shipments", "customer_id",  "INTEGER");
            addColumnIfNotExists(
                    connection,
                    "shipments",
                    "customer_email",
                    "TEXT"
            );
            // Create remaining tables
            statement.execute(pickups);
            statement.execute(pickupAudit);
            statement.execute(dispatches);
            statement.execute(notifications);
            statement.execute(trackingHistory);
            statement.execute(return_requests);
            statement.execute(claims);

            // Unique tracking number
            statement.execute("""
                    CREATE UNIQUE INDEX IF NOT EXISTS
                    idx_shipments_tracking_number
                    ON shipments(tracking_number)
                    """);

            // Notification index
            statement.execute("""
                    CREATE INDEX IF NOT EXISTS
                    idx_notifications_user
                    ON notifications(user_id)
                    """);

            // Tracking history index
            statement.execute("""
                    CREATE INDEX IF NOT EXISTS
                    idx_tracking_history_shipment
                    ON tracking_history(shipment_id)
                    """);

            statement.execute("""
                     CREATE INDEX IF NOT EXISTS idx_addresses_user
                     ON addresses(user_id)
                    """);

            LOGGER.info("Database initialized successfully!");

            LOGGER.info(
                    "Database path: " +
                            new File("Multi-Carrier-Parcel-Shipping-Returns.db")
                                    .getAbsolutePath()
            );

        } catch (SQLException e) {

            LOGGER.log(
                    Level.SEVERE,
                    "Database initialization failed!",
                    e
            );
        }
    }
}