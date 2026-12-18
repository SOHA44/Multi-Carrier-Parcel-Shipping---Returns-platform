package Shipping.Builder_pattern;

import Shipping.shipment;
import Shipping.Couriers_Factory.Courier;
import java.time.LocalDate;

public abstract class shipment_builder {

    protected shipment ship;

    public void create_new_shipment() {
        ship = new shipment();
    }

    public abstract void build_marchent_id(int user_id);
    public abstract void build_customer_id(int customer_id);
    public abstract void build_customer_mail(String customer_email);

    public abstract void build_sender_name(String name);
    public abstract void build_reciever_name(String name);
    public abstract void build_weight(double weight);
    public abstract void build_distance(double distance);
    public abstract void build_description(String description);
    public abstract void build_delivery_address(String address);

    public abstract void build_delivery_date(LocalDate date);
    public abstract void build_status(String status);
    public abstract void build_delivery_days(int days);

    // Shipping information
    public abstract void build_courier(Courier courier);
    public abstract void build_cost(float cost);
    public abstract void build_shipping_type(String type);
    public abstract void build_fragile(boolean fragile);
    public abstract void build_insurance(boolean insurance);
    public abstract void build_service_description(String description);

    public shipment getShipment() {
        return ship;
    }
}