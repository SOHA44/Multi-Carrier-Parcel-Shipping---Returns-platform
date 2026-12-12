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


    private Pickup map(ResultSet rs) throws SQLException {
        return new Pickup(rs.getInt("id"), rs.getInt("shipment_id"), rs.getString("address"),
                LocalDateTime.parse(rs.getString("pickup_time")), rs.getString("status"));
    }
}
