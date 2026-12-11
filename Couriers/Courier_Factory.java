package Couriers;

import Couriers.*;

public class Courier_Factory {
    public Courier create_courier(String name ){
        if (name.equalsIgnoreCase("DHL")){
            return new DHL();
        } else if (name.equalsIgnoreCase("Aramex")) {
            return new Aramex();
        }
        else if (name.equalsIgnoreCase("Bosta")) {
            return new Bosta();
        }
        else if (name.equalsIgnoreCase("FedEX")) {
            return new FedEx();
        }else
            return null ;

    }

}
