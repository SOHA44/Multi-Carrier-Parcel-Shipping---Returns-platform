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
        if(manager.findPickup(pickup.getId()) != null){
            //System.out.println("Pickup " + pickup.getId() + " already exists");
            return;
        }

        pickup.setStatus("SCHEDULED");
        manager.addPickup(pickup);
        //System.out.println("Pickup " + pickup.getId() + " scheduled");
    }
}
