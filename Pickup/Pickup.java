package Pickup;

import java.time.LocalDateTime;

public class Pickup {
    private int id;
    private int shipmentId;
    private String pickupAddress;
    private LocalDateTime pickupTime;
    private String status;


    public Pickup(int id, int shipmentId, String pickupAddress, LocalDateTime pickupTime) {
        this(id, shipmentId, pickupAddress, pickupTime, "PENDING");
    }


    public Pickup(int id, int shipmentId, String pickupAddress, LocalDateTime pickupTime, String status) {
        this.id = id;
        this.shipmentId = shipmentId;
        this.pickupAddress = pickupAddress;
        this.pickupTime = pickupTime;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getShipmentId() { return shipmentId; }
    public String getPickupAddress() { return pickupAddress; }
    public LocalDateTime getPickupTime() { return pickupTime; }
    public String getStatus() { return status; }
    public void setPickupTime(LocalDateTime pickupTime) { this.pickupTime = pickupTime; }
    public void setStatus(String status) { this.status = status; }
}
