package Pickup;

import java.time.LocalDateTime;

public class ReschedulePickupCommand implements PickupCommand {
    private PickupService receiver;
    private int pickupId;
    private LocalDateTime newTime;

    public ReschedulePickupCommand(PickupService receiver, int pickupId, LocalDateTime newTime) {
        this.receiver = receiver;
        this.pickupId = pickupId;
        this.newTime = newTime;
    }

    @Override
    public void execute() {
        receiver.reschedulePickup(pickupId, newTime);
    }
}