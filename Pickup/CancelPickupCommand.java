package Pickup;

public class CancelPickupCommand implements PickupCommand {

    private final PickupManager manager;
    private int pickupId;

    public CancelPickupCommand(PickupManager manager, int pickupId) {
        this.manager = manager;
        this.pickupId = pickupId;
    }

    @Override
    public void execute() {
        Pickup pickup = manager.findPickup(pickupId);

        if (pickup == null || pickup.getStatus().equals("CANCELLED")) {
            return;
        }

        pickup.setStatus("CANCELLED");
        manager.updatePickup(pickup);
        manager.logAction(pickupId, "CANCEL");
    }
}