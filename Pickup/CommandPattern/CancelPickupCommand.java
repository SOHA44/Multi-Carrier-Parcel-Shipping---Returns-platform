package Pickup.CommandPattern;

public class CancelPickupCommand implements PickupCommand {
    private PickupService receiver;
    private int pickupId;

    public CancelPickupCommand(PickupService receiver, int pickupId) {
        this.receiver = receiver;
        this.pickupId = pickupId;
    }

    @Override
    public void execute() {
        receiver.cancelPickup(pickupId);
    }
}