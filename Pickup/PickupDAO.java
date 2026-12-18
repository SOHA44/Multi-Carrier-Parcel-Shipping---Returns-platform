package Pickup;

import Database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class PickupDAO {

    public void save(Pickup pickup) {
        String sql = "INSERT INTO pickups (shipment_id, address, pickup_time, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pickup.getShipmentId());
            ps.setString(2, pickup.getPickupAddress());
            ps.setString(3, pickup.getPickupTime().toString());
            ps.setString(4, pickup.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    pickup.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public void update(Pickup pickup) {
        String sql = "UPDATE pickups SET pickup_time = ?, status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pickup.getPickupTime().toString());
            ps.setString(2, pickup.getStatus());
            ps.setInt(3, pickup.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // Marks the pickup COMPLETED and tells the rest of the system, all in ONE transaction:
    // shipment status -> "Picked Up", a PICKED_UP tracking event, and a notification for the merchant (and customer).
    public void complete(Pickup pickup) {
        String now = LocalDateTime.now().toString();
        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement("UPDATE pickups SET status = ? WHERE id = ?")) {
                    ps.setString(1, pickup.getStatus());
                    ps.setInt(2, pickup.getId());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement("UPDATE shipments SET status = 'Picked Up' WHERE id = ?")) {
                    ps.setInt(1, pickup.getShipmentId());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO tracking_history (shipment_id, status, location, description, event_time) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setInt(1, pickup.getShipmentId());
                    ps.setString(2, "PICKED_UP");
                    ps.setString(3, pickup.getPickupAddress());
                    ps.setString(4, "Parcel picked up from the sender.");
                    ps.setString(5, now);
                    ps.executeUpdate();
                }
                int merchantId = 0;
                int customerId = 0;
                String tracking = null;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT user_id, customer_id, tracking_number FROM shipments WHERE id = ?")) {
                    ps.setInt(1, pickup.getShipmentId());
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        merchantId = rs.getInt("user_id");
                        customerId = rs.getInt("customer_id");
                        tracking = rs.getString("tracking_number");
                    }
                }
                List<Integer> recipients = new ArrayList<>();
                if (merchantId > 0) {
                    recipients.add(merchantId);
                }
                if (customerId > 0 && customerId != merchantId) {
                    recipients.add(customerId);
                }
                for (int userId : recipients) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO notifications (user_id, tracking_number, title, message, type, created_at, is_read) "
                                    + "VALUES (?, ?, ?, ?, ?, ?, 0)")) {
                        ps.setInt(1, userId);
                        ps.setString(2, tracking);
                        ps.setString(3, "Shipment Picked Up");
                        ps.setString(4, "Your shipment " + tracking + " was picked up by the courier.");
                        ps.setString(5, "SHIPMENT_PICKED_UP");
                        ps.setString(6, now);
                        ps.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Pickup findById(int id) {
        String sql = "SELECT * FROM pickups WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? map(rs) : null;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Pickup> findAll() {
        List<Pickup> list = new ArrayList<>();
        String sql = "SELECT * FROM pickups ORDER BY pickup_time";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public boolean shipmentExists(int shipmentId) {
        String sql = "SELECT 1 FROM shipments WHERE id = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, shipmentId);
            return ps.executeQuery().next();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public record ShipmentOption(int id, String trackingNumber, String senderName, String receiverName,
                                 String address) {
        @Override
        public String toString() {
            String trk = (trackingNumber == null || trackingNumber.isBlank()) ? "-" : trackingNumber;
            return "#" + id + "  |  " + trk + "  |  " + senderName + " -> " + receiverName;
        }
    }


    public List<ShipmentOption> findShipmentOptions() {
        List<ShipmentOption> list = new ArrayList<>();
        String sql = """
                SELECT s.id, s.tracking_number, s.sender_name, s.receiver_name, s.delivery_address
                FROM shipments s
                WHERE LOWER(s.status) = 'pending'
                  AND NOT EXISTS (SELECT 1 FROM pickups p
                                  WHERE p.shipment_id = s.id
                                    AND p.status IN ('SCHEDULED', 'CONFIRMED', 'COMPLETED'))
                ORDER BY s.id DESC
                """;
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new ShipmentOption(rs.getInt("id"), rs.getString("tracking_number"),
                        rs.getString("sender_name"), rs.getString("receiver_name"),
                        rs.getString("delivery_address")));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }

    public Map<Integer, String> findPickupStatusByShipment() {
        java.util.Map<Integer, String> map = new java.util.HashMap<>();
        String sql = "SELECT shipment_id, status FROM pickups WHERE status <> 'CANCELLED' ORDER BY id";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                map.put(rs.getInt("shipment_id"), rs.getString("status"));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return map;
    }

    private Pickup map(ResultSet rs) throws SQLException {
        return new Pickup(rs.getInt("id"), rs.getInt("shipment_id"), rs.getString("address"),
                LocalDateTime.parse(rs.getString("pickup_time")), rs.getString("status"));
    }
}