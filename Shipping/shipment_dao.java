
package Shipping;

import Database.DatabaseConnection;
import Shipping.Builder_pattern.shipment_builder;
import Shipping.Builder_pattern.shipment_builder_implementation;
import Users.Session;
import Users.User;
import Tracking.TrackingEvent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

import Shipping.Couriers_Factory.Courier;
import Shipping.Couriers_Factory.Courier_Factory;

import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;
import Shipping.Builder_pattern.shipment_director;
import Shipping.Couriers_Factory.Courier;
import Shipping.Couriers_Factory.Courier_Factory;
public class shipment_dao {

    // ADD SHIPMENT USING CURRENT LOGGED-IN USER

    public boolean addShipment(shipment shipment) {

        User currentUser = Session.get();

        if (currentUser == null) {
            System.out.println("Cannot save shipment: no logged-in user.");
            return false;
        }

        return addShipment(shipment, currentUser.getId());
    }

    // GET CUSTOMER ID BY EMAIL
    public int getCustomerIdByEmail(String customerEmail) {

        if (customerEmail == null || customerEmail.isBlank()) {
            return -1;
        }
        String sql = """
        SELECT id
        FROM users
        WHERE LOWER(TRIM(email)) = LOWER(TRIM(?))
        AND role = 'CUSTOMER'
        """;
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customerEmail.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }


    public String getCustomerEmail(String trackingNumber) {
        String sql = "SELECT customer_email FROM shipments WHERE tracking_number= ?";

        try (Connection connection = DatabaseConnection.getInstance().getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, trackingNumber);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString("customer_email");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving customer email: " + e.getMessage());
        }

        return null;
    }
    
    public boolean hasReturnRequest(String trackingNumber) {

        String sql = "SELECT 1 FROM return_requests WHERE tracking_number = ? LIMIT 1";

        try {
            Connection connection = DatabaseConnection.getInstance().getConnection();

            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, trackingNumber);

            ResultSet result = statement.executeQuery();

            boolean exists = result.next();

            result.close();
            statement.close();

            return exists;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    // ADD SHIPMENT WITH MERCHANT ID

    public boolean addShipment(shipment shipment, int userId) {

        if (shipment == null || shipment.getDeliveryDate() == null) {
            System.out.println("Invalid shipment data.");
            return false;
        }

        if (shipment.getCourier() == null) {
            System.out.println("Please select a courier.");
            return false;
        }

        String sql = """
                INSERT INTO shipments
                (sender_name, receiver_name, delivery_address,
                 weight, distance, description, delivery_date,
                 status, user_id, courier_name, cost, delivery_days,
                 shipping_type, fragile, insurance, service_description,
                 customer_id, customer_email)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection()) {

            connection.setAutoCommit(false);

            try {

                // INSERT SHIPMENT

                int shipmentId;

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     sql,
                                     Statement.RETURN_GENERATED_KEYS
                             )) {

                    statement.setString(1, shipment.getSenderName());
                    statement.setString(2, shipment.getRecieverName());
                    statement.setString(3, shipment.getDeliveryAddress());

                    statement.setDouble(4, shipment.getWeight());
                    statement.setDouble(5, shipment.getDistance());

                    statement.setString(6, shipment.getDescription());
                    statement.setString(7, shipment.getDeliveryDate().toString());
                    statement.setString(8, shipment.getStatus());

                    statement.setInt(9, userId);

                    statement.setString(
                            10,
                            shipment.getCourier().get_courier_name()
                    );

                    statement.setFloat(11, shipment.getCost());
                    statement.setInt(12, shipment.getDeliveryDays());

                    statement.setString(13, shipment.getShippingType());

                    statement.setInt(14, shipment.isFragile() ? 1 : 0);
                    statement.setInt(15, shipment.isInsurance() ? 1 : 0);

                    statement.setString(16, shipment.getServiceDescription());

                    statement.setInt(17, shipment.getCustomer_id());
                    statement.setString(18, shipment.getCustomer_email());

                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Could not retrieve shipment ID."
                            );
                        }

                        shipmentId = keys.getInt(1);
                    }
                }

                // GENERATE TRACKING NUMBER

                String trackingNumber =
                        String.format("TRK-%06d", shipmentId);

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

                // INSERT FIRST TRACKING HISTORY

                String historySQL = """
                        INSERT INTO tracking_history
                        (shipment_id, status, location, description, event_time)
                        VALUES (?, ?, ?, ?, ?)
                        """;

                try (PreparedStatement historyStatement =
                             connection.prepareStatement(historySQL)) {

                    historyStatement.setInt(1, shipmentId);
                    historyStatement.setString(2, "SHIPMENT_CREATED");
                    historyStatement.setNull(3, Types.VARCHAR);

                    historyStatement.setString(
                            4,
                            "Shipment created successfully."
                    );

                    historyStatement.setString(
                            5,
                            LocalDateTime.now().toString()
                    );

                    historyStatement.executeUpdate();
                }

                // CREATE NOTIFICATION

                String notificationSql = """
                    INSERT INTO notifications
                    (user_id, tracking_number, title, message, type, created_at, is_read)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """;

                String notificationTime = LocalDateTime.now().toString();

                try (PreparedStatement notificationStatement =
                             connection.prepareStatement(notificationSql)) {

                    // 1. Notify Customer
                    notificationStatement.setInt(1, shipment.getCustomer_id());
                    notificationStatement.setString(2, trackingNumber);
                    notificationStatement.setString(3, "Shipment Created");
                    notificationStatement.setString(
                            4,
                            "A shipment has been created for you. Tracking Number: "
                                    + trackingNumber
                    );
                    notificationStatement.setString(5, "SHIPMENT_CREATED");
                    notificationStatement.setString(6, notificationTime);
                    notificationStatement.setInt(7, 0);
                    notificationStatement.executeUpdate();

                    // 2. Notify Merchant
                    notificationStatement.setInt(1, userId);
                    notificationStatement.setString(2, trackingNumber);
                    notificationStatement.setString(3, "Shipment Created");
                    notificationStatement.setString(
                            4,
                            "Shipment for customer "
                                    + shipment.getCustomer_email()
                                    + " has been created successfully. Tracking Number: "
                                    + trackingNumber
                    );
                    notificationStatement.setString(5, "SHIPMENT_CREATED");
                    notificationStatement.setString(6, notificationTime);
                    notificationStatement.setInt(7, 0);
                    notificationStatement.executeUpdate();
                }

                // COMMIT TRANSACTION

                connection.commit();

                // UPDATE JAVA OBJECT

                shipment.setId(shipmentId);
                shipment.setUserId(userId);
                shipment.setTrackingNumber(trackingNumber);

                return true;

            } catch (SQLException e) {

                connection.rollback();

                e.printStackTrace();

                return false;

            } finally {

                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {

            e.printStackTrace();

            return false;
        }
    }

    // GET SHIPMENT BY ID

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

    // GET SHIPMENT BY TRACKING NUMBER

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

    // GET ALL SHIPMENTS FOR SPECIFIC MERCHANT

    public List<shipment> getAllShipments() {

        List<shipment> shipments = new ArrayList<>();

        String sql = """
                SELECT * FROM shipments
                ORDER BY id DESC
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    shipments.add(mapShipment(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return shipments;
    }
    // get all shipments
    public List<shipment> getAllShipments_forspecific_marchent(int userId) {

        List<shipment> shipments = new ArrayList<>();

        String sql = """
                SELECT * FROM shipments
                WHERE user_id = ?
                ORDER BY id DESC
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {
                    shipments.add(mapShipment(rs));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return shipments;
    }

    // UPDATE SHIPMENT

    public boolean updateShipment(shipment shipment) {

        if (shipment == null || shipment.getDeliveryDate() == null) {
            return false;
        }

        if (shipment.getCourier() == null) {
            return false;
        }

        String sql = """
                UPDATE shipments
                SET sender_name = ?,
                    receiver_name = ?,
                    delivery_address = ?,
                    weight = ?,
                    distance = ?,
                    description = ?,
                    delivery_date = ?,
                    status = ?,
                    courier_name = ?,
                    cost = ?,
                    delivery_days = ?,
                    shipping_type = ?,
                    fragile = ?,
                    insurance = ?,
                    service_description = ?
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

            statement.setString(
                    9,
                    shipment.getCourier().get_courier_name()
            );

            statement.setFloat(10, shipment.getCost());
            statement.setInt(11, shipment.getDeliveryDays());

            statement.setString(12, shipment.getShippingType());

            statement.setInt(13, shipment.isFragile() ? 1 : 0);
            statement.setInt(14, shipment.isInsurance() ? 1 : 0);

            statement.setString(15, shipment.getServiceDescription());

            statement.setInt(16, shipment.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // DELETE SHIPMENT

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

    // MAP RESULTSET TO SHIPMENT USING BUILDER PATTERN

// MAP RESULTSET TO SHIPMENT USING BUILDER + DIRECTOR PATTERNS

    private shipment mapShipment(ResultSet rs) throws SQLException {

        // 1. Read shipment information from the database

        int shipmentId = rs.getInt("id");

        int merchantId = rs.getInt("user_id");

        int customerId = rs.getInt("customer_id");

        String customerEmail = rs.getString("customer_email");

        String senderName = rs.getString("sender_name");

        String receiverName = rs.getString("receiver_name");

        String deliveryAddress = rs.getString("delivery_address");

        double weight = rs.getDouble("weight");

        double distance = rs.getDouble("distance");

        String description = rs.getString("description");

        LocalDate deliveryDate =
                LocalDate.parse(rs.getString("delivery_date"));

        String status = rs.getString("status");

        int deliveryDays = rs.getInt("delivery_days");

        float cost = rs.getFloat("cost");

        // 2. Restore courier using Factory Pattern

        String courierName = rs.getString("courier_name");

        Courier courier = null;

        if (courierName != null) {

            Courier_Factory factory = new Courier_Factory();

            courier = factory.create_courier(courierName);
        }

        // 3. Restore shipping type

        String shippingType = rs.getString("shipping_type");

        // 4. Restore decorator options

        boolean fragile = rs.getInt("fragile") == 1;

        boolean insurance = rs.getInt("insurance") == 1;

        String serviceDescription =
                rs.getString("service_description");

        // 5. Create Director and Builder

        shipment_director director = new shipment_director();

        shipment_builder_implementation builder =
                new shipment_builder_implementation();

        director.setshipment(builder);

        // 6. Director constructs the complete shipment

        director.construct_shipment(
                merchantId,
                customerId,
                customerEmail,
                senderName,
                receiverName,
                deliveryAddress,
                weight,
                distance,
                description,
                deliveryDate,
                deliveryDays,
                status,
                courier,
                cost,
                shippingType,
                fragile,
                insurance,
                serviceDescription
        );

        // 7. Get the completed shipment

        shipment s = director.getshipment();

        // 8. Restore database-generated information

        s.setId(shipmentId);

        s.setTrackingNumber(rs.getString("tracking_number"));

        return s;
    }


    // GET TRACKING HISTORY BY SHIPMENT ID

    public List<TrackingEvent> getTrackingHistory(int shipmentId) {

        List<TrackingEvent> events = new ArrayList<>();

        String sql = """
                SELECT id, shipment_id, status, location,
                       description, event_time
                FROM tracking_history
                WHERE shipment_id = ?
                ORDER BY event_time ASC, id ASC
                """;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, shipmentId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    String eventTimeValue = rs.getString("event_time");

                    TrackingEvent event = new TrackingEvent(
                            rs.getInt("id"),
                            rs.getInt("shipment_id"),
                            rs.getString("status"),
                            rs.getString("location"),
                            rs.getString("description"),
                            LocalDateTime.parse(eventTimeValue)
                    );

                    events.add(event);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return events;
    }

    public boolean updateShipmentStatus(
            int shipmentId,
            String newStatus,
            String location,
            String description
    ) {

        if (shipmentId <= 0 ||
                newStatus == null ||
                newStatus.isBlank()) {
            return false;
        }

        String currentStatus;
        int merchantId;
        int customerId;
        String trackingNumber;

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection()) {

            connection.setAutoCommit(false);

            try {

                // 1. Get shipment data and lock the row
                String selectSql = """
                    SELECT status, user_id, customer_id, tracking_number
                    FROM shipments
                    WHERE id = ?
                    """;

                try (PreparedStatement ps =
                             connection.prepareStatement(selectSql)) {

                    ps.setInt(1, shipmentId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            connection.rollback();
                            return false;
                        }

                        currentStatus = rs.getString("status");
                        merchantId = rs.getInt("user_id");
                        customerId = rs.getInt("customer_id");
                        trackingNumber = rs.getString("tracking_number");
                    }
                }

                // 2. Validate status transition
                String normalizedCurrent = currentStatus == null
                        ? ""
                        : currentStatus.trim()
                        .toUpperCase()
                        .replace(" ", "_")
                        .replace("-", "_");

                String normalizedNew = newStatus.trim()
                        .toUpperCase()
                        .replace(" ", "_")
                        .replace("-", "_");

                boolean validTransition =
                        (normalizedCurrent.equals("PICKED_UP")
                                && normalizedNew.equals("IN_TRANSIT"))
                                ||
                                (normalizedCurrent.equals("IN_TRANSIT")
                                        && normalizedNew.equals("OUT_FOR_DELIVERY"))
                                ||
                                (normalizedCurrent.equals("OUT_FOR_DELIVERY")
                                        && normalizedNew.equals("DELIVERED"));

                if (!validTransition) {
                    connection.rollback();
                    return false;
                }

                // 3. Update shipment status
                String displayStatus = switch (normalizedNew) {
                    case "IN_TRANSIT" -> "In Transit";
                    case "OUT_FOR_DELIVERY" -> "Out For Delivery";
                    case "DELIVERED" -> "Delivered";
                    default -> throw new SQLException("Invalid status.");
                };

                String updateSql = """
                    UPDATE shipments
                    SET status = ?
                    WHERE id = ?
                    """;

                try (PreparedStatement ps =
                             connection.prepareStatement(updateSql)) {

                    ps.setString(1, displayStatus);
                    ps.setInt(2, shipmentId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Shipment status update failed.");
                    }
                }

                // 4. Insert tracking history
                String historySql = """
                    INSERT INTO tracking_history
                    (shipment_id, status, location, description, event_time)
                    VALUES (?, ?, ?, ?, ?)
                    """;

                try (PreparedStatement ps =
                             connection.prepareStatement(historySql)) {

                    ps.setInt(1, shipmentId);
                    ps.setString(2, normalizedNew);

                    if (location == null || location.isBlank()) {
                        ps.setNull(3, Types.VARCHAR);
                    } else {
                        ps.setString(3, location);
                    }

                    ps.setString(4, description == null
                            ? "Shipment status updated to " + displayStatus
                            : description);

                    ps.setString(5, LocalDateTime.now().toString());

                    ps.executeUpdate();
                }

                // 5. Prepare notification
                String notificationTitle = switch (normalizedNew) {
                    case "IN_TRANSIT" -> "Shipment In Transit";
                    case "OUT_FOR_DELIVERY" -> "Out For Delivery";
                    case "DELIVERED" -> "Shipment Delivered";
                    default -> "Shipment Update";
                };

                String notificationType = switch (normalizedNew) {
                    case "IN_TRANSIT" -> "SHIPMENT_IN_TRANSIT";
                    case "OUT_FOR_DELIVERY" -> "OUT_FOR_DELIVERY";
                    case "DELIVERED" -> "SHIPMENT_DELIVERED";
                    default -> normalizedNew;
                };

                String notificationMessage =
                        "Shipment " + trackingNumber +
                                " status has been updated to " + displayStatus + ".";

                String notificationSql = """
                    INSERT INTO notifications
                    (user_id, tracking_number, title, message,
                     type, created_at, is_read)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """;

                // 6. Notify merchant and customer without duplicates
                List<Integer> recipients = new ArrayList<>();

                if (merchantId > 0) {
                    recipients.add(merchantId);
                }

                if (customerId > 0 && customerId != merchantId) {
                    recipients.add(customerId);
                }

                try (PreparedStatement ps =
                             connection.prepareStatement(notificationSql)) {

                    for (int recipientId : recipients) {

                        ps.setInt(1, recipientId);
                        ps.setString(2, trackingNumber);
                        ps.setString(3, notificationTitle);
                        ps.setString(4, notificationMessage);
                        ps.setString(5, notificationType);
                        ps.setString(6, LocalDateTime.now().toString());
                        ps.setInt(7, 0);

                        ps.executeUpdate();
                    }
                }

                // 7. Commit everything
                connection.commit();
                return true;

            } catch (SQLException | RuntimeException e) {

                connection.rollback();
                e.printStackTrace();
                return false;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

}