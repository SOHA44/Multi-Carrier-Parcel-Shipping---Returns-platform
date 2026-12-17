package Pickup.CommandPattern;

public class CompletePickupCommand implements PickupCommand {
    private PickupService receiver;
    private int pickupId;

    public CompletePickupCommand(PickupService receiver, int pickupId) {
        this.receiver = receiver;
        this.pickupId = pickupId;
    }

    @Override
    public void execute() {
        receiver.completePickup(pickupId);
    }
}