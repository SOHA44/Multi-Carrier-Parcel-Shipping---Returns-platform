
package Notifications;

import Database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    // Save a new notification
    public void saveNotification(Notification notification) {

        String sql = """
                INSERT INTO notifications
                (user_id, tracking_number, title, message,
                 type, created_at, is_read)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (
                Connection conn =
                        DatabaseConnection.getInstance().getConnection();

                PreparedStatement query = conn.prepareStatement(sql)
        ) {

            query.setInt(1, notification.getUserId());
            query.setString(2, notification.getTrackingNumber());
            query.setString(3, notification.getTitle());
            query.setString(4, notification.getMessage());
            query.setString(5, notification.getType());
            query.setString(6, notification.getCreatedAt());
            query.setBoolean(7, notification.isRead());

            query.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // Get all notifications for a specific user
    public List<Notification> getNotificationsForUser(int userId) {

        List<Notification> notifications = new ArrayList<>();

        String sql = """
                SELECT *
                FROM notifications
                WHERE user_id = ?
                ORDER BY created_at DESC
                """;

        try (
                Connection conn =
                        DatabaseConnection.getInstance().getConnection();

                PreparedStatement query = conn.prepareStatement(sql)
        ) {

            query.setInt(1, userId);

            ResultSet result = query.executeQuery();

            while (result.next()) {

                Notification notification = new Notification(
                        result.getInt("id"),
                        result.getInt("user_id"),
                        result.getString("tracking_number"),
                        result.getString("title"),
                        result.getString("message"),
                        result.getString("type"),
                        result.getString("created_at"),
                        result.getBoolean("is_read")
                );

                notifications.add(notification);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return notifications;
    }

    // Mark one notification as read
    public void markAsRead(int notificationId, int userId) {

        String sql = """
                UPDATE notifications
                SET is_read = 1
                WHERE id = ? AND user_id = ?
                """;

        try (
                Connection conn =
                        DatabaseConnection.getInstance().getConnection();

                PreparedStatement query = conn.prepareStatement(sql)
        ) {

            query.setInt(1, notificationId);
            query.setInt(2, userId);

            query.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    // Mark all notifications as read for a specific user
    public void markAllAsRead(int userId) {

        String sql = """
                UPDATE notifications
                SET is_read = 1
                WHERE user_id = ?
                """;

        try (
                Connection conn =
                        DatabaseConnection.getInstance().getConnection();

                PreparedStatement query = conn.prepareStatement(sql)
        ) {

            query.setInt(1, userId);

            query.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
