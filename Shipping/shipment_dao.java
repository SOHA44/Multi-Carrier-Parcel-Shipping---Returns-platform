package Shipping;

import Database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class shipment_dao {

    public boolean addShipment(shipment shipment) {

        String sql = """
                INSERT INTO shipments
                (sender_name, receiver_name, delivery_address,
                 weight, distance, description, delivery_date, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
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

            int affectedRows = statement.executeUpdate();

            if (affectedRows > 0) {

                // Get the automatically generated ID
                String idSQL = "SELECT last_insert_rowid()";

                try (Statement idStatement = connection.createStatement();
                     ResultSet rs = idStatement.executeQuery(idSQL)) {

                    if (rs.next()) {
                        shipment.setId(rs.getInt(1));
                    }
                }

                return true;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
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



    public List<shipment> getAllShipments() {

        List<shipment> shipments = new ArrayList<>();

        String sql = "SELECT * FROM shipments ORDER BY id DESC";

        try (Connection connection =
                     DatabaseConnection.getInstance().getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql);

             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {

                shipment s = mapShipment(rs);

                shipments.add(s);
            }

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

        // Set the remaining properties
        s.setId(rs.getInt("id"));
        s.setDeliveryDate(
                LocalDate.parse(rs.getString("delivery_date"))
        );
        s.setStatus(rs.getString("status"));

        return s;
    }

}