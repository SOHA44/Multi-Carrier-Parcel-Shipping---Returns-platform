package Shipping.Builder_pattern;

import Shipping.shipment;
import Shipping.Couriers_Factory.Courier;
import java.time.LocalDate;

public class shipment_builder_implementation extends shipment_builder {

    @Override
    public void build_marchent_id(int user_id) {
        ship.setUserId(user_id);
    }

    @Override
    public void build_customer_id(int customer_id) {
        ship.setcustmoer_id(customer_id);
    }

    @Override
    public void build_customer_mail(String customer_email) {
        ship.setcustomer_email(customer_email);
    }

    @Override
    public void build_sender_name(String name) {
        ship.setSenderName(name);
    }

    @Override
    public void build_reciever_name(String name) {
        ship.setRecieverName(name);
    }

    @Override
    public void build_weight(double weight) {
        ship.setWeight(weight);
    }

    @Override
    public void build_distance(double distance) {
        ship.setDistance(distance);
    }

    @Override
    public void build_description(String description) {
        ship.setDescription(description);
    }

    @Override
    public void build_delivery_address(String address) {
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

    @Override
    public void build_courier(Courier courier) {
        ship.setCourier(courier);
    }

    @Override
    public void build_cost(float cost) {
        ship.setCost(cost);
    }

    @Override
    public void build_shipping_type(String type) {
        ship.setShippingType(type);
    }

    @Override
    public void build_fragile(boolean fragile) {
        ship.setFragile(fragile);
    }

    @Override
    public void build_insurance(boolean insurance) {
        ship.setInsurance(insurance);
    }

    @Override
    public void build_service_description(String description) {
        ship.setServiceDescription(description);
    }
}