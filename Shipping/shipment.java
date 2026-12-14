package Shipping;
import Couriers.Courier;
import java.time.LocalDate;

public class shipment {
    private int id;
    private int userId;
    private String trackingNumber;
    private String senderName;
    private String recieverName;
    private String deliveryAddress;
    private double weight;
    private double distance;
    private String description;
    private LocalDate DeliveryDate;
    private String status;
    private Courier courier;
    private basic_shipping shipping;
    private float cost;

    public shipment() {
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    // Owner User ID
    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getUserId() {
        return userId;
    }

    // Tracking Number
    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    // Sender
    public void setSenderName(String senderName) {
        if (senderName == null || senderName.isBlank()) {
            throw new IllegalArgumentException("please fill sender name");
        }
        this.senderName = senderName;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setRecieverName(String recieverName) {
        if (recieverName == null || recieverName.isBlank()) {
            throw new IllegalArgumentException("please fill reciever name");
        }
        this.recieverName = recieverName;
    }

    public String getRecieverName() {
        return recieverName;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        if (deliveryAddress == null || deliveryAddress.isBlank()) {
            throw new IllegalArgumentException("please fill delivery address");
        }
        this.deliveryAddress = deliveryAddress;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setWeight(double weight) {
        if (weight <= 0) {
            throw new IllegalArgumentException("weight must not be negative or zero");
        }
        this.weight = weight;
    }

    public double getWeight() {
        return weight;
    }

    public void setDistance(double distance) {
        if (distance <= 0) {
            throw new IllegalArgumentException("distance must not be negative or zero");
        }
        this.distance = distance;
    }

    public double getDistance() {
        return distance;
    }

    public void setDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("please fill description");
        }
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
    public shipment copy() {
        shipment copiedShipment = new shipment();

        copiedShipment.setSenderName(this.senderName);
        copiedShipment.setRecieverName(this.recieverName);
        copiedShipment.setDeliveryAddress(this.deliveryAddress);
        copiedShipment.setWeight(this.weight);
        copiedShipment.setDistance(this.distance);
        copiedShipment.setDescription(this.description);

        return copiedShipment;
    }

    public LocalDate getDeliveryDate() {
        return DeliveryDate;
    }

    public void setDeliveryDate(LocalDate actualDeliveryDate) {
        this.DeliveryDate = actualDeliveryDate;
    }
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
