package ReturnsClaims;

import Database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RequestDAO {

    private final Connection connection;

    public RequestDAO() {
        try {
            connection = DatabaseConnection.getInstance().getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("Database connection failed", e);
        }
    }

    // Add a return request and copy the merchant ID from the shipment.
    public boolean addReturn(String trackingNumber, int userId,
                             String customerEmail, String reason) {

        String sql = """
                INSERT INTO return_requests
                (shipment_id, tracking_number, user_id, merchant_id,
                 customer_email, reason)
                SELECT id, tracking_number, ?, user_id, ?, ?
                FROM shipments
                WHERE tracking_number = ? AND user_id IS NOT NULL
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, customerEmail);
            ps.setString(3, reason);
            ps.setString(4, trackingNumber);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Add a claim and copy the merchant ID from the shipment.
    public boolean addClaim(String trackingNumber, int userId,
                            String customerEmail, String problemType,
                            String description) {

        String sql = """
                INSERT INTO claims
                (shipment_id, tracking_number, customer_id, merchant_id,
                 customer_email, problem_type, description)
                SELECT id, tracking_number, ?, user_id, ?, ?, ?
                FROM shipments
                WHERE tracking_number = ? AND user_id IS NOT NULL
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, customerEmail);
            ps.setString(3, problemType);
            ps.setString(4, description);
            ps.setString(5, trackingNumber);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<RequestRecord> getAllRequests() throws SQLException {
        List<RequestRecord> result = new ArrayList<>();

        String returns = """
                SELECT return_id, tracking_number, user_id, customer_email, reason, status, created_at
                FROM return_requests
                ORDER BY created_at DESC
                """;

        try (PreparedStatement ps = connection.prepareStatement(returns);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new RequestRecord(
                        "Return", rs.getInt("return_id"),
                        rs.getString("tracking_number"), rs.getInt("user_id"),
                        rs.getString("customer_email"), rs.getString("reason"),
                        rs.getString("status"), rs.getString("created_at")
                ));
            }
        }

        String claims = """
                SELECT claim_id, tracking_number, customer_id, customer_email,
                       problem_type, description, status, created_at
                FROM claims
                ORDER BY created_at DESC
                """;

        try (PreparedStatement ps = connection.prepareStatement(claims);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new RequestRecord(
                        "Claim", rs.getInt("claim_id"),
                        rs.getString("tracking_number"), rs.getInt("customer_id"),
                        rs.getString("customer_email"),
                        rs.getString("problem_type") + " - " + rs.getString("description"),
                        rs.getString("status"), rs.getString("created_at")
                ));
            }
        }

        sortByCreatedAt(result);
        return result;
    }

    // Get requests submitted by one customer.
    public List<RequestRecord> getCustomerRequests(int customerId) throws SQLException {
        List<RequestRecord> result = new ArrayList<>();

        String returns = """
                SELECT return_id, tracking_number, user_id, customer_email,
                       reason, status, created_at
                FROM return_requests
                WHERE user_id = ?
                ORDER BY created_at DESC
                """;
        try (PreparedStatement ps = connection.prepareStatement(returns)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new RequestRecord(
                            "Return", rs.getInt("return_id"),
                            rs.getString("tracking_number"), rs.getInt("user_id"),
                            rs.getString("customer_email"), rs.getString("reason"),
                            rs.getString("status"), rs.getString("created_at")
                    ));
                }
            }
        }

        String claims = """
                SELECT claim_id, tracking_number, customer_id, customer_email,
                       problem_type, description, status, created_at
                FROM claims
                WHERE customer_id = ?
                ORDER BY created_at DESC
                """;
        try (PreparedStatement ps = connection.prepareStatement(claims)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new RequestRecord(
                            "Claim", rs.getInt("claim_id"),
                            rs.getString("tracking_number"), rs.getInt("customer_id"),
                            rs.getString("customer_email"),
                            rs.getString("problem_type") + " - " + rs.getString("description"),
                            rs.getString("status"), rs.getString("created_at")
                    ));
                }
            }
        }

        sortByCreatedAt(result);
        return result;
    }

    // Get only return requests belonging to a merchant.
    public List<RequestRecord> getMerchantReturns(int merchantId) throws SQLException {
        List<RequestRecord> result = new ArrayList<>();
        String sql = """
                SELECT return_id, tracking_number, user_id, customer_email,
                       reason, status, created_at
                FROM return_requests
                WHERE merchant_id = ?
                ORDER BY created_at DESC
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, merchantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new RequestRecord(
                            "Return", rs.getInt("return_id"),
                            rs.getString("tracking_number"), rs.getInt("user_id"),
                            rs.getString("customer_email"), rs.getString("reason"),
                            rs.getString("status"), rs.getString("created_at")
                    ));
                }
            }
        }
        return result;
    }

    // Get only claims belonging to a merchant.
    public List<RequestRecord> getMerchantClaims(int merchantId) throws SQLException {
        List<RequestRecord> result = new ArrayList<>();
        String sql = """
                SELECT claim_id, tracking_number, customer_id, customer_email, problem_type, description, status, created_at
                FROM claims
                WHERE merchant_id = ?
                ORDER BY created_at DESC
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, merchantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(new RequestRecord(
                            "Claim", rs.getInt("claim_id"),
                            rs.getString("tracking_number"), rs.getInt("customer_id"),
                            rs.getString("customer_email"),
                            rs.getString("problem_type") + " - " + rs.getString("description"),
                            rs.getString("status"), rs.getString("created_at")
                    ));
                }
            }
        }
        return result;
    }

    private void sortByCreatedAt(List<RequestRecord> requests) {
        requests.sort((a, b) ->
                (b.getCreatedAt() == null ? "" : b.getCreatedAt())
                        .compareTo(a.getCreatedAt() == null ? "" : a.getCreatedAt()));
    }




    public boolean updateReturnStatus(int returnId, int merchantId, String status) {
        return updateStatus("return_requests", "return_id", returnId, merchantId, status);
    }

    public boolean updateClaimStatus(int claimId, int merchantId, String status) {
        return updateStatus("claims", "claim_id", claimId, merchantId, status);
    }

    private boolean updateStatus(
            String table,
            String idColumn,
            int id,
            int merchantId,
            String status
    ) {
        if (!status.equals("Accepted") && !status.equals("Rejected")) {
            return false;
        }

        String sql = "UPDATE " + table +
                " SET status = ? WHERE " + idColumn +
                " = ? AND merchant_id = ? AND status = 'Pending'";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, id);
            ps.setInt(3, merchantId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

}
