
package Shipping;

import Shipping.Couriers_Factory.Courier;
import Shipping.Decorator_pattern.basic_shipping;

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
    private int deliveryDays;
    private String shippingType;
    private boolean fragile;
    private boolean insurance;
    private String serviceDescription;
    private int  custmoer_id ;
    private String customer_email;
    public shipment() {
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getUserId() {
        return userId;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setSenderName(String senderName) {
        if (senderName == null || senderName.isBlank()) {
            throw new IllegalArgumentException("Please fill sender name");
        }
        this.senderName = senderName;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setRecieverName(String recieverName) {
        if (recieverName == null || recieverName.isBlank()) {
            throw new IllegalArgumentException("Please fill receiver name");
        }
        this.recieverName = recieverName;
    }

    public String getRecieverName() {
        return recieverName;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        if (deliveryAddress == null || deliveryAddress.isBlank()) {
            throw new IllegalArgumentException("Please fill delivery address");
        }
        this.deliveryAddress = deliveryAddress;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setWeight(double weight) {
        if (weight <= 0) {
            throw new IllegalArgumentException("Weight must be greater than zero");
        }
        this.weight = weight;
    }

    public double getWeight() {
        return weight;
    }

    public void setDistance(double distance) {
        if (distance <= 0) {
            throw new IllegalArgumentException("Distance must be greater than zero");
        }
        this.distance = distance;
    }

    public double getDistance() {
        return distance;
    }

    public void setDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Please fill description");
        }
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDeliveryDate() {
        return DeliveryDate;
    }

    public void setDeliveryDate(LocalDate deliveryDate) {
        if (deliveryDate == null) {
            throw new IllegalArgumentException("Delivery date cannot be null");
        }
        this.DeliveryDate = deliveryDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Status cannot be empty");
        }
        this.status = status;
    }

    public Courier getCourier() {
        return courier;
    }

    public void setCourier(Courier courier) {
        this.courier = courier;
    }

    public basic_shipping getShipping() {
        return shipping;
    }

    public void setShipping(basic_shipping shipping) {
        this.shipping = shipping;
    }

    public float getCost() {
        return cost;
    }

    public void setCost(float cost) {
        if (cost < 0) {
            throw new IllegalArgumentException("Cost cannot be negative");
        }
        this.cost = cost;
    }
    public int getDeliveryDays() {
        return deliveryDays;
    }

    public void setDeliveryDays(int deliveryDays) {
        this.deliveryDays = deliveryDays;
    }
    // Shipping Type
    public String getShippingType() {
        return shippingType;
    }

    public void setShippingType(String shippingType) {
        if (shippingType == null || shippingType.isBlank()) {
            throw new IllegalArgumentException("Shipping type cannot be empty");
        }
        this.shippingType = shippingType;
    }

    // Fragile Service
    public boolean isFragile() {
        return fragile;
    }

    public void setFragile(boolean fragile) {
        this.fragile = fragile;
    }

    // Insurance Service
    public boolean isInsurance() {
        return insurance;
    }

    public void setInsurance(boolean insurance) {
        this.insurance = insurance;
    }

    // Final service description from Decorator Pattern
    public String getServiceDescription() {
        return serviceDescription;
    }

    public void setServiceDescription(String serviceDescription) {
        this.serviceDescription = serviceDescription;
    }
    public void setcustmoer_id(int custmoer_id) {
        this.custmoer_id = custmoer_id;
    }

    public int getCustomer_id() {
        return custmoer_id;
    }

    public void setcustomer_email(String customer_email) {
        this.customer_email = customer_email;
    }

    public String getCustomer_email() {
        return customer_email; }


    // Prototype Design Pattern
    public shipment copy() {

        // Create a new shipment object
        shipment copiedShipment = new shipment();

        // Copy basic shipment information
        copiedShipment.setSenderName(this.senderName);
        copiedShipment.setRecieverName(this.recieverName);
        copiedShipment.setDeliveryAddress(this.deliveryAddress);
        copiedShipment.setWeight(this.weight);
        copiedShipment.setDistance(this.distance);
        copiedShipment.setDescription(this.description);

        // Copy delivery information
        if (this.DeliveryDate != null) {
            copiedShipment.setDeliveryDate(this.DeliveryDate);
        }

        if (this.status != null) {
            copiedShipment.setStatus(this.status);
        }

        // Copy identification information
        copiedShipment.setUserId(this.userId);
        copiedShipment.setTrackingNumber(this.trackingNumber);
        copiedShipment.setId(this.id);

        // Copy courier and shipping information
        copiedShipment.setCost(this.cost);
        copiedShipment.setCourier(this.courier);
        copiedShipment.setShipping(this.shipping);
        copiedShipment.setDeliveryDays(this.deliveryDays);

        // Copy shipping type
        if (this.shippingType != null) {
            copiedShipment.setShippingType(this.shippingType);
        }

        // Copy additional services (Decorator Pattern)
        copiedShipment.setFragile(this.fragile);
        copiedShipment.setInsurance(this.insurance);
        copiedShipment.setServiceDescription(this.serviceDescription);

        return copiedShipment;
    }
}
