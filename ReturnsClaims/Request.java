package ReturnsClaims;

public abstract class Request {

    private final int id;
    private final String shipmentTrackingNum;
    private final int userId;
    private final String customerEmail;
    private String status;

    protected Request(int id, String shipmentTrackingNum, int userId, String customerEmail, String status) {
        this.id = id;
        this.shipmentTrackingNum = shipmentTrackingNum;
        this.userId = userId;
        this.customerEmail = customerEmail;
        this.status = status;
    }

    protected Request(String shipmentTrackingNum,
                      int userId, String customerEmail) {

        this(0, shipmentTrackingNum, userId, customerEmail, "Pending");
    }

    public int getId() {
        return id;
    }

    public String getShipmentTrackingNum() {
        return shipmentTrackingNum;
    }

    public int getUserId() {
        return userId;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
