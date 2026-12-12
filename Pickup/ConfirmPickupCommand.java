package Pickup;

public class ConfirmPickupCommand implements PickupCommand {

    private PickupManager manager;
    private int pickupId;

    public ConfirmPickupCommand(PickupManager manager, int pickupId) {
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
            throw new PickupValidationException("Cannot confirm a cancelled pickup");
        }
        if (pickup.getStatus().equals("CONFIRMED")) {
            throw new PickupValidationException("Pickup is already confirmed");
        }
        if (!pickup.getStatus().equals("SCHEDULED")) {
            throw new PickupValidationException("Only scheduled pickups can be confirmed");
        }

        pickup.setStatus("CONFIRMED");
        manager.updatePickup(pickup);
        manager.logAction(pickupId, "CONFIRM");
    }
}