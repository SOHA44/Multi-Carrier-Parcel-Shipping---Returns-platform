package Tracking;
import java.time.LocalDateTime;

public class TrackingEvent {
    private int id;
    private int shipmentId;
    private String status;
    private String location;
    private String description;
    private LocalDateTime eventTime;

    public TrackingEvent(int id, int shipmentId, String status, String location, String description, LocalDateTime eventTime) {
        this.id = id;
        this.shipmentId = shipmentId;
        this.status = status;
        this.location = location;
        this.description = description;
        this.eventTime = eventTime;
    }

    public int getId() {
        return id;
    }

    public int getShipmentId() {
        return shipmentId;
    }

    public String getStatus() {
        return status;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getEventTime() {
        return eventTime;
    }
}
