package Pickup;

public class SchedulePickupCommand implements PickupCommand {

    private PickupManager manager;
    private Pickup pickup;

    public SchedulePickupCommand(PickupManager manager, Pickup pickup) {
        this.manager = manager;
        this.pickup = pickup;
    }

    @Override
    public void execute() {
        pickup.setStatus("SCHEDULED");
        manager.addPickup(pickup);
        manager.logAction(pickup.getId(), "SCHEDULE");
    }
}