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

        if (pickup == null || pickup.getStatus().equals("CANCELLED")) {
            return;
        }

//        if (pickup.getStatus().equals("CANCELLED")) {
//            System.out.println("Cannot reschedule a cancelled pickup");
//            return;
//        }

        pickup.setPickupTime(newTime);
        //System.out.println("Pickup " + pickupId + " rescheduled to " + newTime);
    }
}
