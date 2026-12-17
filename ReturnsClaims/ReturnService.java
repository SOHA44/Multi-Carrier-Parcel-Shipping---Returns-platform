
package ReturnsClaims;

public class ReturnService extends Request {

    private final String reason;

    public ReturnService(int returnId, String trackingNumber, int userId,
                         String customerEmail, String reason, String status) {
        super(returnId, trackingNumber, userId, customerEmail, status);
        this.reason = reason;
    }

    public ReturnService(String trackingNumber, int userId, String customerEmail, String reason) {
        super(trackingNumber, userId, customerEmail);
        this.reason = reason;
    }


    public ReturnService(int returnId, String trackingNumber, int userId, String reason, String status) {
        this(returnId, trackingNumber, userId, null, reason, status);
    }

    public ReturnService(String trackingNumber, int userId, String reason) {
        this(trackingNumber, userId, null, reason);
    }

    public int getReturnId() {
        return getId();
    }

    public String getReason() {
        return reason;
    }
}
