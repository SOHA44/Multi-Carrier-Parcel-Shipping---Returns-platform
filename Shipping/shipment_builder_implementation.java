package Shipping;

public class shipment_builder_implementation extends shipment_builder{
    @Override
    public void biuld_sender_name(String name) {
        ship.setSenderName(name);
    }
    @Override
    public void biuld_reciever_name(String name) {
        ship.setRecieverName(name);
    }
    @Override
    public void biuld_delivery_address(String address) {
        ship.setDeliveryAddress(address);
    }
    @Override
    public void biuld_description(String description) {
        ship.setDescription(description);
    }
    @Override
    public void biuld_weight(double weight) {
        ship.setWeight(weight);
    }

    @Override
    public void build_distance(double distance) {
        ship.setDistance(distance);
    }
}
