package Pickup;

public class CompletePickupCommand implements PickupCommand {

    private PickupManager manager;
    private int pickupId;

    public CompletePickupCommand(PickupManager manager, int pickupId) {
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
            throw new PickupValidationException("Cannot complete a cancelled pickup");
        }
        if (pickup.getStatus().equals("COMPLETED")) {
            throw new PickupValidationException("Pickup is already completed");
        }
        if (!pickup.getStatus().equals("CONFIRMED")) {
            throw new PickupValidationException("Only confirmed pickups can be completed");
        }

        pickup.setStatus("COMPLETED");
        manager.updatePickup(pickup);
        manager.logAction(pickupId, "COMPLETE");
    }
}