package Pickup;

public class CancelPickupCommand implements PickupCommand {
    private PickupManager manager;
    private int pickupid;

    public CancelPickupCommand(PickupManager manager, int pickuoid) {
        this.manager = manager;
        this.pickupid = pickuoid;
    }

    @Override
    public void execute(){
        Pickup pickup = manager.findPickup(pickupid);

        if (pickup == null || pickup.getStatus().equals("CANCELLED")) {
            return;
        }

//        if(pickup.getStatus().equals("CANCELLED")){
//            System.out.println("Pickup " + pickupid + " is already cancelled");
//            return;
//        }

        pickup.setStatus("CANCELLED");
        //System.out.println("Pickup " + pickupid + " cancelled");
    }
}
