package Pickup;

import java.time.LocalDateTime;

public class Dispatch {

    private int shipmentId;
    private int staffId;
    private String staffName;
    private LocalDateTime assignedTime;

    public Dispatch(int shipmentId, int staffId, String staffName) {
        this(shipmentId, staffId, staffName, LocalDateTime.now());
    }


    public Dispatch(int shipmentId, int staffId, String staffName, LocalDateTime assignedTime) {
        this.shipmentId = shipmentId;
        this.staffId = staffId;
        this.staffName = staffName;
        this.assignedTime = assignedTime;
    }

    public int getShipmentId() { return shipmentId; }
    public int getStaffId() { return staffId; }
    public String getStaffName() { return staffName; }
    public LocalDateTime getAssignedTime() { return assignedTime; }
}