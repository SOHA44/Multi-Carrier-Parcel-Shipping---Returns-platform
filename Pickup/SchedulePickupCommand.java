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
        manager.addPickup(pickup);
        pickup.setStatus("SCHEDULED");
        manager.updatePickup(pickup);
        manager.logAction(pickup.getId(), "SCHEDULE");
    }
}