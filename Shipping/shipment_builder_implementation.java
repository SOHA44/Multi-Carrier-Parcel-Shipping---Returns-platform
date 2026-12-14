//package Shipping;
//
//import java.time.LocalDate;
//
//public class shipment_builder_implementation extends shipment_builder{
//    @Override
//    public void biuld_sender_name(String name) {
//        ship.setSenderName(name);
//    }
//    @Override
//    public void biuld_reciever_name(String name) {
//        ship.setRecieverName(name);
//    }
//    @Override
//    public void biuld_delivery_address(String address) {
//        ship.setDeliveryAddress(address);
//    }
//    @Override
//    public void biuld_description(String description) {
//        ship.setDescription(description);
//    }
//    @Override
//    public void biuld_weight(double weight) {
//        ship.setWeight(weight);
//    }
//
//    @Override
//    public void build_distance(double distance) {
//        ship.setDistance(distance);
//    }
//    public void build_delivery_date(LocalDate date) {
//        ship.setDeliveryDate(date);
//    }
//
//    @Override
//    public void build_status(String status) {
//        ship.setStatus(status);
//    }
//}
package Shipping;

import java.time.LocalDate;

public class shipment_builder_implementation extends shipment_builder {

    @Override
    public void biuld_sender_name(String name) {
        ship.setSenderName(name);
    }

    @Override
    public void biuld_reciever_name(String name) {
        ship.setRecieverName(name);
    }

    @Override
    public void biuld_weight(double weight) {
        ship.setWeight(weight);
    }

    @Override
    public void build_distance(double distance) {
        ship.setDistance(distance);
    }

    @Override
    public void biuld_description(String description) {
        ship.setDescription(description);
    }

    @Override
    public void biuld_delivery_address(String address) {
        ship.setDeliveryAddress(address);
    }

    @Override
    public void build_delivery_date(LocalDate date) {
        ship.setDeliveryDate(date);
    }

    @Override
    public void build_status(String status) {
        ship.setStatus(status);
    }
    @Override
    public void build_delivery_days(int days) {
        ship.setDeliveryDays(days);
    }
}