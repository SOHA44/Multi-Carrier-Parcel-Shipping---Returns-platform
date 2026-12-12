package Pickup;

import java.time.LocalDateTime;

public class Dispatch {

    private int pickupId;
    private int staffId;
    private String staffName;
    private LocalDateTime assignedTime;

    public Dispatch(int pickupId, int staffId, String staffName) {
        this(pickupId, staffId, staffName, LocalDateTime.now());
    }


    public Dispatch(int pickupId, int staffId, String staffName, LocalDateTime assignedTime) {
        this.pickupId = pickupId;
        this.staffId = staffId;
        this.staffName = staffName;
        this.assignedTime = assignedTime;
    }

    public int getPickupId() { return pickupId; }
    public int getStaffId() { return staffId; }
    public String getStaffName() { return staffName; }
    public LocalDateTime getAssignedTime() { return assignedTime; }
}