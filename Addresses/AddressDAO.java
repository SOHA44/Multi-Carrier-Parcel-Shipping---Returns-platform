
package Addresses;

import Database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AddressDAO {


    public void saveAddress(Address address) {

        String checkSql = """
        SELECT COUNT(*) FROM addresses
        WHERE user_id = ?
        """;

        String insertSql = """
    INSERT INTO addresses
    (user_id, label, country, city, area, street,
     building, apartment, postal_code, is_default)
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    """;

        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {

            boolean isFirstAddress;

            try (PreparedStatement check = conn.prepareStatement(checkSql)) {
                check.setInt(1, address.getUserId());
                try (ResultSet rs = check.executeQuery()) {
                    rs.next();
                    isFirstAddress = rs.getInt(1) == 0;
                }
            }

            address.setDefault(isFirstAddress);

            try (PreparedStatement ps = conn.prepareStatement(
                    insertSql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, address.getUserId());
                ps.setString(2, address.getLabel());
                ps.setString(3, address.getCountry());
                ps.setString(4, address.getCity());
                ps.setString(5, address.getArea());
                ps.setString(6, address.getStreet());
                ps.setString(7, address.getBuilding());
                ps.setString(8, address.getApartment());
                ps.setString(9, address.getPostalCode());
                ps.setInt(10, isFirstAddress ? 1 : 0);

                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        address.setId(keys.getInt(1));
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save address", e);
        }
    }


    public List<Address> getAddressesByUserId(int userId) {

        List<Address> addresses = new ArrayList<>();

        String sql = """
            SELECT * FROM addresses
            WHERE user_id = ?
            """;

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    addresses.add(mapAddress(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load addresses", e);
        }

        return addresses;
    }

    public void updateAddress(Address address) {

        String sql = """
        UPDATE addresses SET
        label = ?, country = ?, city = ?, area = ?,
        street = ?, building = ?, apartment = ?, postal_code = ?
        WHERE id = ? AND user_id = ?
        """;

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, address.getLabel());
            ps.setString(2, address.getCountry());
            ps.setString(3, address.getCity());
            ps.setString(4, address.getArea());
            ps.setString(5, address.getStreet());
            ps.setString(6, address.getBuilding());
            ps.setString(7, address.getApartment());
            ps.setString(8, address.getPostalCode());
            ps.setInt(9, address.getId());
            ps.setInt(10, address.getUserId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update address", e);
        }
    }

    public void deleteAddress(int addressId, int userId) {

        String sql = """
            DELETE FROM addresses
            WHERE id = ? AND user_id = ?
            """;

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, addressId);
            ps.setInt(2, userId);

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete address", e);
        }
    }

    public void setDefaultAddress(int addressId, int userId) {

        String resetSql = """
            UPDATE addresses SET is_default = 0
            WHERE user_id = ?
            """;

        String setSql = """
            UPDATE addresses SET is_default = 1
            WHERE id = ? AND user_id = ?
            """;

        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {

            conn.setAutoCommit(false);

            try (PreparedStatement reset = conn.prepareStatement(resetSql);
                 PreparedStatement set = conn.prepareStatement(setSql)) {

                reset.setInt(1, userId);
                reset.executeUpdate();

                set.setInt(1, addressId);
                set.setInt(2, userId);

                int updated = set.executeUpdate();

                if (updated == 0) {
                    throw new SQLException("Address not found for this user.");
                }

                conn.commit();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to set default address", e);
        }
    }

    private Address mapAddress(ResultSet rs) throws SQLException {

        return new Address(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getString("label"),
                rs.getString("country"),
                rs.getString("city"),
                rs.getString("area"),
                rs.getString("street"),
                rs.getString("building"),
                rs.getString("apartment"),
                rs.getString("postal_code"),
                rs.getInt("is_default") == 1
        );
    }


    public Address getDefaultAddressByUserId(int userId) {

        String sql = """
        SELECT * FROM addresses
        WHERE user_id = ? AND is_default = 1
        LIMIT 1
        """;

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapAddress(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load default address", e);
        }

        return null;
    }
}
