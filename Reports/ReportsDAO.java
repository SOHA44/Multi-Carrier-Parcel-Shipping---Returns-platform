package Reports;

import Database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReportsDAO {

    public static class Summary {
        private final int totalShipments;
        private final double totalShippingCost;
        private final int delivered;
        private final int pending;
        private final int pickedUp;
        private final int inTransit;
        private final int outForDelivery;
        private final int shipmentCreated;
        private final int processing;
        private final int shipped;
        private final int returned;
        private final int failed;
        private final int cancelled;
        private final int toBeReturned;
        private final int returnRequests;
        private final int claims;
        private final double deliveryRate;
        private final double averageDeliveryDays;

        public Summary(int totalShipments, double totalShippingCost,
                       int delivered, int pending, int pickedUp, int inTransit,
                       int outForDelivery, int shipmentCreated, int processing,
                       int shipped, int returned, int failed, int cancelled,
                       int toBeReturned, int returnRequests, int claims,
                       double deliveryRate, double averageDeliveryDays) {
            this.totalShipments = totalShipments;
            this.totalShippingCost = totalShippingCost;
            this.delivered = delivered;
            this.pending = pending;
            this.pickedUp = pickedUp;
            this.inTransit = inTransit;
            this.outForDelivery = outForDelivery;
            this.shipmentCreated = shipmentCreated;
            this.processing = processing;
            this.shipped = shipped;
            this.returned = returned;
            this.failed = failed;
            this.cancelled = cancelled;
            this.toBeReturned = toBeReturned;
            this.returnRequests = returnRequests;
            this.claims = claims;
            this.deliveryRate = deliveryRate;
            this.averageDeliveryDays = averageDeliveryDays;
        }

        public int getTotalShipments() { return totalShipments; }
        public double getTotalShippingCost() { return totalShippingCost; }
        public int getDelivered() { return delivered; }
        public int getPending() { return pending; }
        public int getPickedUp() { return pickedUp; }
        public int getInTransit() { return inTransit; }
        public int getOutForDelivery() { return outForDelivery; }
        public int getShipmentCreated() { return shipmentCreated; }
        public int getProcessing() { return processing; }
        public int getShipped() { return shipped; }
        public int getReturned() { return returned; }
        public int getFailed() { return failed; }
        public int getCancelled() { return cancelled; }
        public int getToBeReturned() { return toBeReturned; }
        public int getReturnRequests() { return returnRequests; }
        public int getClaims() { return claims; }
        public double getDeliveryRate() { return deliveryRate; }
        public double getAverageDeliveryDays() { return averageDeliveryDays; }
    }

    public static class CourierReport {
        private final String courier;
        private final int shipments;
        private final int delivered;
        private final double totalCost;
        private final double averageCost;
        private final double averageDeliveryDays;
        private final double deliveryRate;

        public CourierReport(String courier, int shipments, int delivered,
                             double totalCost, double averageCost,
                             double averageDeliveryDays, double deliveryRate) {
            this.courier = courier;
            this.shipments = shipments;
            this.delivered = delivered;
            this.totalCost = totalCost;
            this.averageCost = averageCost;
            this.averageDeliveryDays = averageDeliveryDays;
            this.deliveryRate = deliveryRate;
        }

        public String getCourier() { return courier; }
        public int getShipments() { return shipments; }
        public int getDelivered() { return delivered; }
        public double getTotalCost() { return totalCost; }
        public double getAverageCost() { return averageCost; }
        public double getAverageDeliveryDays() { return averageDeliveryDays; }
        public double getDeliveryRate() { return deliveryRate; }
    }

    private final Connection connection;

    public ReportsDAO() {
        try {
            connection = DatabaseConnection.getInstance().getConnection();
        } catch (SQLException e) {
            throw new RuntimeException("Could not connect to the database.", e);
        }
    }

    public Summary getSummary(Integer merchantId) throws SQLException {
        String ownerFilter = "";
        if (merchantId != null) {
            ownerFilter = " WHERE user_id = ? ";
        }

        String sql = """
                SELECT
                    COUNT(*) AS total,
                    COALESCE(SUM(cost), 0) AS total_cost,

                    SUM(CASE WHEN LOWER(TRIM(status)) IN ('delivered', 'complete', 'completed')
                        THEN 1 ELSE 0 END) AS delivered,

                    SUM(CASE WHEN LOWER(TRIM(status)) = 'pending'
                        THEN 1 ELSE 0 END) AS pending,

                    SUM(CASE WHEN LOWER(TRIM(status)) IN ('picked up', 'picked_up')
                        THEN 1 ELSE 0 END) AS picked_up,

                    SUM(CASE WHEN LOWER(TRIM(status)) IN ('in transit', 'in_transit', 'intransit')
                        THEN 1 ELSE 0 END) AS in_transit,

                    SUM(CASE WHEN LOWER(TRIM(status)) IN ('out for delivery', 'out_for_delivery')
                        THEN 1 ELSE 0 END) AS out_for_delivery,

                    SUM(CASE WHEN LOWER(TRIM(status)) IN ('shipment_created', 'shipment created', 'created')
                        THEN 1 ELSE 0 END) AS shipment_created,

                    SUM(CASE WHEN LOWER(TRIM(status)) = 'processing'
                        THEN 1 ELSE 0 END) AS processing,

                    SUM(CASE WHEN LOWER(TRIM(status)) IN ('shipped', 'dispatched')
                        THEN 1 ELSE 0 END) AS shipped,

                    SUM(CASE WHEN LOWER(TRIM(status)) IN ('returned', 'return completed', 'refunded')
                        THEN 1 ELSE 0 END) AS returned,

                    SUM(CASE WHEN LOWER(TRIM(status)) LIKE '%fail%'
                              OR LOWER(TRIM(status)) LIKE '%exception%'
                        THEN 1 ELSE 0 END) AS failed,

                    SUM(CASE WHEN LOWER(TRIM(status)) LIKE '%cancel%'
                        THEN 1 ELSE 0 END) AS cancelled

                FROM shipments
                """ + ownerFilter;

        int total;
        double cost;
        int delivered;
        int pending;
        int pickedUp;
        int inTransit;
        int outForDelivery;
        int shipmentCreated;
        int processing;
        int shipped;
        int returned;
        int failed;
        int cancelled;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (merchantId != null) {
                ps.setInt(1, merchantId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();

                total = rs.getInt("total");
                cost = rs.getDouble("total_cost");
                delivered = rs.getInt("delivered");
                pending = rs.getInt("pending");
                pickedUp = rs.getInt("picked_up");
                inTransit = rs.getInt("in_transit");
                outForDelivery = rs.getInt("out_for_delivery");
                shipmentCreated = rs.getInt("shipment_created");
                processing = rs.getInt("processing");
                shipped = rs.getInt("shipped");
                returned = rs.getInt("returned");
                failed = rs.getInt("failed");
                cancelled = rs.getInt("cancelled");
            }
        }

        String requestFilter = "";
        if (merchantId != null) {
            requestFilter = " WHERE merchant_id = ? ";
        }

        int returnRequestCount = count(
                "SELECT COUNT(*) FROM return_requests" + requestFilter,
                merchantId
        );

        int claimCount = count(
                "SELECT COUNT(*) FROM claims" + requestFilter,
                merchantId
        );

        String acceptedFilter = merchantId == null
                ? " WHERE LOWER(TRIM(status)) = 'accepted' "
                : " WHERE merchant_id = ? AND LOWER(TRIM(status)) = 'accepted' ";

        int acceptedReturnCount = count(
                "SELECT COUNT(*) FROM return_requests" + acceptedFilter,
                merchantId
        );

        int acceptedClaimCount = count(
                "SELECT COUNT(*) FROM claims" + acceptedFilter,
                merchantId
        );

        int acceptedRequests = acceptedReturnCount + acceptedClaimCount;

        String avgSql = """
                SELECT AVG(
                    julianday(delivered.event_time) - julianday(created.event_time)
                ) AS average_days
                FROM shipments s
                JOIN tracking_history created
                  ON created.shipment_id = s.id
                 AND LOWER(created.status) IN ('shipment_created', 'created')
                JOIN tracking_history delivered
                  ON delivered.shipment_id = s.id
                 AND LOWER(delivered.status) IN ('delivered', 'complete', 'completed')
                """;
        if (merchantId != null) {
            avgSql += " WHERE s.user_id = ? ";
        }

        double averageDays = 0;

        try (PreparedStatement ps = connection.prepareStatement(avgSql)) {
            if (merchantId != null) {
                ps.setInt(1, merchantId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    averageDays = rs.getDouble("average_days");
                }
            }
        }

        double rate = 0;
        if (total != 0) {
            rate = delivered * 100.0 / total;
        }

        return new Summary(
                total, cost, delivered, pending, pickedUp, inTransit,
                outForDelivery, shipmentCreated, processing, shipped,
                returned, failed, cancelled, acceptedRequests,
                returnRequestCount, claimCount, rate, averageDays
        );
    }

    public List<CourierReport> getCourierReports(Integer merchantId) throws SQLException {
        List<CourierReport> reports = new ArrayList<>();

        String sql = """
                SELECT
                    s.courier_name,
                    COUNT(*) AS shipments,
                    SUM(CASE WHEN LOWER(s.status) IN ('delivered', 'complete', 'completed')
                        THEN 1 ELSE 0 END) AS delivered,
                    COALESCE(SUM(s.cost), 0) AS total_cost,
                    COALESCE(AVG(s.cost), 0) AS average_cost,
                    COALESCE(AVG(s.delivery_days), 0) AS average_days
                FROM shipments s
                """;

        if (merchantId != null) {
            sql += " WHERE s.user_id = ? ";
        }

        sql += """
                GROUP BY s.courier_name
                ORDER BY shipments DESC
                """;

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (merchantId != null) {
                ps.setInt(1, merchantId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int shipments = rs.getInt("shipments");
                    int delivered = rs.getInt("delivered");
                    double rate = 0;
                    if (shipments != 0) {
                        rate = delivered * 100.0 / shipments;
                    }

                    String courierName = rs.getString("courier_name");
                    if (courierName == null) {
                        courierName = "Not specified";
                    }
                    reports.add(new CourierReport(
                            courierName,
                            shipments,
                            delivered,
                            rs.getDouble("total_cost"),
                            rs.getDouble("average_cost"),
                            rs.getDouble("average_days"),
                            rate
                    ));
                }
            }
        }

        return reports;
    }

    private int count(String sql, Integer merchantId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (merchantId != null) {
                ps.setInt(1, merchantId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }
        }
    }
}
