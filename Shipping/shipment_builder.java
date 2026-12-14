//package Shipping;
//
//import java.time.LocalDate;
//
//public abstract class shipment_builder {
//    protected shipment ship;
//    public void create_new_shipment(){
//        ship=new shipment();
//    }
//    public abstract void biuld_sender_name(String name);
//    public abstract void biuld_reciever_name(String name);
//    public abstract void biuld_weight(double weight);
//    public abstract void build_distance(double distance);
//    public abstract void biuld_description(String description);
//    public abstract void biuld_delivery_address(String address);
//    public abstract void build_delivery_date(LocalDate date);
//    public abstract void build_status(String status);
//
//    public shipment getShipment(){
//        return ship;
//    }
//
//}
package Shipping;

import java.time.LocalDate;

public abstract class shipment_builder {

    protected shipment ship;

    public void create_new_shipment() {
        ship = new shipment();
    }

    public abstract void biuld_sender_name(String name);

    public abstract void biuld_reciever_name(String name);

    public abstract void biuld_weight(double weight);

    public abstract void build_distance(double distance);

    public abstract void biuld_description(String description);

    public abstract void biuld_delivery_address(String address);

    public abstract void build_delivery_date(LocalDate date);

    public abstract void build_status(String status);
    public abstract void build_delivery_days(int days);
    public shipment getShipment() {
        return ship;
    }
}