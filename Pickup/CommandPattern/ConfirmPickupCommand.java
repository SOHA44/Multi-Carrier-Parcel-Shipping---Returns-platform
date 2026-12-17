package Pickup.CommandPattern;

public class ConfirmPickupCommand implements PickupCommand {
    private PickupService receiver;
    private int pickupId;

    public ConfirmPickupCommand(PickupService receiver, int pickupId) {
        this.receiver = receiver;
        this.pickupId = pickupId;
    }

    @Override
    public void execute() {
        receiver.confirmPickup(pickupId);
    }
}