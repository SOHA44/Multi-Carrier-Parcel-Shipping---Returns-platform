package Shipping;

public abstract class shipment_builder {
    protected shipment ship;
    public void create_new_shipment(){
        ship=new shipment();
    }
    public abstract void biuld_sender_name(String name);
    public abstract void biuld_reciever_name(String name);
    public abstract void biuld_weight(double weight);
    public abstract void build_distance(double distance);
    public abstract void biuld_description(String description);
    public abstract void biuld_delivery_address(String address);
    public shipment getShipment(){
        return ship;
    }

}
