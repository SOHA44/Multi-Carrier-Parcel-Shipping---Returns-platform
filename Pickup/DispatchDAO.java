package Pickup;

import Database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DispatchDAO {


    public record StaffMember(int id, String name) {
        @Override
        public String toString() {
            return name;
        }
    }


    public List<StaffMember> findStaff() {
        List<StaffMember> list = new ArrayList<>();
        String sql = "SELECT id, full_name FROM users WHERE role = 'DISPATCH_STAFF' ORDER BY full_name";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new StaffMember(rs.getInt("id"), rs.getString("full_name")));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return list;
    }


    public void save(Dispatch d) {
        String sql = "INSERT OR REPLACE INTO dispatches (shipment_id, staff_id, staff_name, assigned_time) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, d.getShipmentId());
            ps.setInt(2, d.getStaffId());
            ps.setString(3, d.getStaffName());
            ps.setString(4, d.getAssignedTime().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public Map<Integer, Dispatch> findAll() {
        Map<Integer, Dispatch> map = new HashMap<>();
        String sql = "SELECT * FROM dispatches";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                map.put(rs.getInt("shipment_id"), new Dispatch(rs.getInt("shipment_id"), rs.getInt("staff_id"),
                        rs.getString("staff_name"), LocalDateTime.parse(rs.getString("assigned_time"))));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return map;
    }


    public int countActiveForStaffOnDay(int staffId, String date, int ignorePickupId) {
        String sql = """
                SELECT COUNT(*) FROM dispatches d
                JOIN pickups p ON p.shipment_id = d.shipment_id
                WHERE d.staff_id = ?
                  AND substr(p.pickup_time, 1, 10) = ?
                  AND p.status IN ('SCHEDULED', 'CONFIRMED')
                  AND p.id <> ?
                """;
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, staffId);
            ps.setString(2, date);
            ps.setInt(3, ignorePickupId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}