package Pickup;

import java.time.LocalDateTime;

public class ReschedulePickupCommand implements PickupCommand {

    private PickupManager manager;
    private int pickupId;
    private LocalDateTime newTime;

    public ReschedulePickupCommand(PickupManager manager, int pickupId, LocalDateTime newTime) {
        this.manager = manager;
        this.pickupId = pickupId;
        this.newTime = newTime;
    }

    @Override
    public void execute() {
        Pickup pickup = manager.findPickup(pickupId);

        if (pickup == null) {
            throw new PickupValidationException("Pickup not found");
        }
        if (pickup.getStatus().equals("CANCELLED")) {
            throw new PickupValidationException("Cannot reschedule a cancelled pickup");
        }
        if (pickup.getStatus().equals("COMPLETED")) {
            throw new PickupValidationException("Cannot reschedule a completed pickup");
        }

        manager.validateReschedule(pickup, newTime);
        pickup.setPickupTime(newTime);
        if (pickup.getStatus().equals("CONFIRMED")) {
            pickup.setStatus("SCHEDULED");
        }
        manager.updatePickup(pickup);
        manager.logAction(pickupId, "RESCHEDULE");
    }
}