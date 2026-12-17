package ReturnsClaims;

public class RequestRecord {

    private final String requestType;
    private final int requestId;
    private final String trackingNumber;
    private final int userId;
    private final String customerEmail;
    private final String details;
    private final String status;
    private final String createdAt;

    public RequestRecord(String requestType, int requestId, String trackingNumber, int userId, String customerEmail, String details, String status, String createdAt) {
        this.requestType = requestType;
        this.requestId = requestId;
        this.trackingNumber = trackingNumber;
        this.userId = userId;
        this.customerEmail = customerEmail;
        this.details = details;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getRequestType() { return requestType; }
    public int getRequestId() { return requestId; }
    public String getTrackingNumber() { return trackingNumber; }
    public int getUserId() { return userId; }
    public String getCustomerEmail() { return customerEmail; }
    public String getDetails() { return details; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
}
