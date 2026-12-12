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

        if (pickup == null) {
            throw new PickupValidationException("Pickup not found");
        }
        if (pickup.getStatus().equals("CANCELLED")) {
            throw new PickupValidationException("Pickup is already cancelled");
        }
        if (pickup.getStatus().equals("COMPLETED")) {
            throw new PickupValidationException("Cannot cancel a completed pickup");
        }

        pickup.setStatus("CANCELLED");
        manager.updatePickup(pickup);
        manager.logAction(pickupId, "CANCEL");
    }
}