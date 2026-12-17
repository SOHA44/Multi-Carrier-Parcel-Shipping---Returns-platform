package Shipping.Builder_pattern;

import Shipping.shipment;

import java.time.LocalDate;

public abstract class shipment_builder {

    protected shipment ship;

    public void create_new_shipment() {
        ship = new shipment();
    }
   public abstract void build_marchent_id(int user_id);
    public abstract void biuld_sender_name(String name);

    public abstract void biuld_reciever_name(String name);

    public abstract void biuld_weight(double weight);

    public abstract void build_distance(double distance);

    public abstract void biuld_description(String description);

    public abstract void biuld_delivery_address(String address);

    public abstract void build_delivery_date(LocalDate date);

    public abstract void build_status(String status);
    public abstract void build_delivery_days(int days);
    public abstract void build_customer_id(int customer_id);
    public abstract void build_customer_mail(String customer_emil);
    public shipment getShipment() {
        return ship;
    }
}