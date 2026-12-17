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