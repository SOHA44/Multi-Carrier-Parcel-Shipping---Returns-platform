package Shipping.Builder_pattern;

import Shipping.shipment;

public class shipment_director {
    private shipment_builder director;

    public void setshipment(shipment_builder sb) {
        director=sb;
    }
    public shipment getshipment(){
        return director.getShipment();
    }
    public void construct_shipment(String senderName,String recieverName,String deliveryAddress,double weight,double distance,String description){
        if (director==null){
            throw new IllegalArgumentException("please set director");
        }
        director.create_new_shipment();
        director.biuld_sender_name(senderName);
        director.biuld_reciever_name(recieverName);
        director.biuld_delivery_address(deliveryAddress);
        director.biuld_description(description);
        director.build_distance(distance);
        director.biuld_weight(weight);
    }


}
