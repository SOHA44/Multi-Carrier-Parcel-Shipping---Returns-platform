package Shipping;
import Database.DatabaseConnection;
import Users.Session;
import Users.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class shipment_dao {
    public boolean addShipment(shipment shipment) {

        User currentUser = Session.get();
        if (currentUser == null) {
            System.out.println("Cannot save shipment: no logged-in user.");
            return false;
        }
        return addShipment(shipment, currentUser.getId());
    }
    // Saves shipment with its owner.
    public boolean addShipment(shipment shipment, int userId) {

        String sql = """
                INSERT INTO shipments
                (sender_name, receiver_name, delivery_address,
                 weight, distance, description, delivery_date,
                 status, user_id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        Connection connection = null;
        try {
            connection = DatabaseConnection.getInstance().getConnection();
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, shipment.getSenderName());
                statement.setString(2, shipment.getRecieverName());
                statement.setString(3, shipment.getDeliveryAddress());
                statement.setDouble(4, shipment.getWeight());
                statement.setDouble(5, shipment.getDistance());
                statement.setString(6, shipment.getDescription());
                statement.setString(7, shipment.getDeliveryDate().toString());
                statement.setString(8, shipment.getStatus());
                statement.setInt(9, userId);
                statement.executeUpdate();
            }
            int shipmentId;

            try (Statement idStatement = connection.createStatement();
                 ResultSet rs = idStatement.executeQuery("SELECT last_insert_rowid()")) {
                if (!rs.next()) {
                    throw new SQLException("Could not retrieve shipment ID.");
                }

                shipmentId = rs.getInt(1);
            }

            // Generate tracking number.
            String trackingNumber = String.format("TRK-%06d", shipmentId);

            // Save tracking number in database.
            String updateSQL = """
                    UPDATE shipments
                    SET tracking_number = ?
                    WHERE id = ?
                    """;

            try (PreparedStatement updateStatement =
                         connection.prepareStatement(updateSQL)) {

                updateStatement.setString(1, trackingNumber);
                updateStatement.setInt(2, shipmentId);

                updateStatement.executeUpdate();
            }

            // Add the first tracking history event.
            String historySQL = """
                    INSERT INTO tracking_history
                    (shipment_id, status, location, description, event_time)
                    VALUES (?, ?, ?, ?, ?)
                    """;

            try (PreparedStatement historyStatement =
                         connection.prepareStatement(historySQL)) {

                historyStatement.setInt(1, shipmentId);
                historyStatement.setString(2, "SHIPMENT_CREATED");
                historyStatement.setNull(3, java.sql.Types.VARCHAR);
                historyStatement.setString(4, "Shipment created successfully.");
                historyStatement.setString(
                        5, LocalDateTime.now().toString()
                );

                historyStatement.executeUpdate();
            }

            // Commit all database changes.
            connection.commit();

            // Update the Java object.
            shipment.setId(shipmentId);
            shipment.setUserId(userId);
            shipment.setTrackingNumber(trackingNumber);

            return true;

        } catch (SQLException e) {

            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    rollbackException.printStackTrace();
                }
            }

            e.printStackTrace();
            return false;

        } finally {

            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                    connection.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public shipment getShipmentById(int id) {

        String sql = "SELECT * FROM shipments WHERE id = ?";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return mapShipment(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Search shipment using its tracking number.
    public shipment getShipmentByTrackingNumber(String trackingNumber) {

        String sql = """
                SELECT * FROM shipments
                WHERE tracking_number = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, trackingNumber);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return mapShipment(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<shipment> getAllShipments() {

        List<shipment> shipments = new ArrayList<>();

        String sql = "SELECT * FROM shipments ORDER BY id DESC";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {shipments.add(mapShipment(rs));}

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return shipments;
    }

    public boolean updateShipment(shipment shipment) {

        String sql = """
                UPDATE shipments
                SET sender_name = ?,
                    receiver_name = ?,
                    delivery_address = ?,
                    weight = ?,
                    distance = ?,
                    description = ?,
                    delivery_date = ?,
                    status = ?
                WHERE id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, shipment.getSenderName());
            statement.setString(2, shipment.getRecieverName());
            statement.setString(3, shipment.getDeliveryAddress());
            statement.setDouble(4, shipment.getWeight());
            statement.setDouble(5, shipment.getDistance());
            statement.setString(6, shipment.getDescription());
            statement.setString(7, shipment.getDeliveryDate().toString());
            statement.setString(8, shipment.getStatus());
            statement.setInt(9, shipment.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean deleteShipment(int id) {

        String sql = "DELETE FROM shipments WHERE id = ?";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    private shipment mapShipment(ResultSet rs) throws SQLException {

        shipment_director director = new shipment_director();

        director.setshipment(new shipment_builder_implementation());

        director.construct_shipment(
                rs.getString("sender_name"),
                rs.getString("receiver_name"),
                rs.getString("delivery_address"),
                rs.getDouble("weight"),
                rs.getDouble("distance"),
                rs.getString("description")
        );

        shipment s = director.getshipment();

        s.setId(rs.getInt("id"));

        s.setDeliveryDate(
                LocalDate.parse(rs.getString("delivery_date"))
        );
        s.setStatus(rs.getString("status"));
        // Map ownership and tracking information.
        s.setUserId(rs.getInt("user_id"));
        s.setTrackingNumber(rs.getString("tracking_number"));

        return s;
    }
}