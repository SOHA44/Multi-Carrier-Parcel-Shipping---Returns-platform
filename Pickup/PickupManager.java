package Pickup;

import java.util.ArrayList;

public class PickupManager {
    private ArrayList<Pickup> pickups = new ArrayList<>();

    public void addPickup(Pickup pickup){
        pickups.add(pickup);
    }

    public void executeCommand(PickupCommand command){
        command.execute();
    }

    public ArrayList<Pickup> getAllPickups(){
        return pickups;
    }

    public Pickup findPickup(int id){
        for(Pickup p : pickups){
            if(p.getId() == id){
                return p;
            }
        }
        return null;
    }
}
