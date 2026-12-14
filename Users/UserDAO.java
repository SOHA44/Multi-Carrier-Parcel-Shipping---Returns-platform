package Users;

import Database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public boolean emailExists(String email) {
        String sql = "SELECT id FROM users WHERE email = ?";

        try (
                Connection conn = DatabaseConnection.getInstance().getConnection();
                PreparedStatement query = conn.prepareStatement(sql)
        ) {
            query.setString(1, email);

            ResultSet result = query.executeQuery();
            return result.next();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public void saveUser(User user) {

        String sql = """
            INSERT INTO users
            (full_name, email, password_hash, role)
            VALUES (?, ?, ?, ?)
            """;

        try (
                Connection conn = DatabaseConnection.getInstance().getConnection();
                PreparedStatement query = conn.prepareStatement(sql)
        ) {

            query.setString(1, user.getFullName());
            query.setString(2, user.getEmail());
            query.setString(3, user.getPasswordHash());
            query.setString(4, user.getRole().name());

            query.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public User findByEmail(String email) {

        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement query = conn.prepareStatement(sql)) {

            query.setString(1, email);

            ResultSet result = query.executeQuery();

            if (result.next()) {

                return new User(
                        result.getInt("id"),
                        result.getString("full_name"),
                        result.getString("email"),
                        result.getString("password_hash"),
                        UserRole.valueOf(result.getString("role"))
                );
            }

            return null;

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }


    public void updateName(int id, String fullName) {

        String sql = "UPDATE users SET full_name = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement query = conn.prepareStatement(sql)) {

            query.setString(1, fullName);
            query.setInt(2, id);

            query.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void updateEmail(int id, String email) {

        String sql = "UPDATE users SET email = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement query = conn.prepareStatement(sql)) {

            query.setString(1, email);
            query.setInt(2, id);

            query.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void updatePassword(int id, String passwordHash) {

        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement query = conn.prepareStatement(sql)) {

            query.setString(1, passwordHash);
            query.setInt(2, id);

            query.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}