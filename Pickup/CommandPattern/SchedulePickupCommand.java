package Pickup.CommandPattern;

import Pickup.Pickup;

public class SchedulePickupCommand implements PickupCommand {
    private PickupService receiver;
    private Pickup pickup;

    public SchedulePickupCommand(PickupService receiver, Pickup pickup) {
        this.receiver = receiver;
        this.pickup = pickup;
    }

    @Override
    public void execute() {
        receiver.schedulePickup(pickup);
    }
}