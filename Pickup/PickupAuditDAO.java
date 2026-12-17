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

public class PickupAuditDAO {

    public record AuditEntry(int id, int pickupId, int shipmentId, String action, String time, String performedBy) {}

    public void add(int pickupId, int shipmentId, String action, String performedBy) {
        String sql = "INSERT INTO pickup_audit (pickup_id, shipment_id, action, action_time, performed_by) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (pickupId > 0) {
                ps.setInt(1, pickupId);
            } else {
                ps.setNull(1, java.sql.Types.INTEGER);
            }
            ps.setInt(2, shipmentId);
            ps.setString(3, action);
            ps.setString(4, LocalDateTime.now().toString());
            ps.setString(5, performedBy);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public List<AuditEntry> findAll() {
        List<AuditEntry> list = new ArrayList<>();
        String sql = "SELECT * FROM pickup_audit ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new AuditEntry(rs.getInt("id"), rs.getInt("pickup_id"), rs.getInt("shipment_id"),
                        rs.getString("action"), rs.getString("action_time"),
                        rs.getString("performed_by")));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }


    public List<AuditEntry> findByPickup(int pickupId) {
        List<AuditEntry> list = new ArrayList<>();
        String sql = "SELECT * FROM pickup_audit WHERE pickup_id = ? ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pickupId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new AuditEntry(rs.getInt("id"), rs.getInt("pickup_id"), rs.getInt("shipment_id"),
                        rs.getString("action"), rs.getString("action_time"),
                        rs.getString("performed_by")));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }
}