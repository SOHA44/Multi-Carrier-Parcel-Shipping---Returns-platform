package Shipping.Builder_pattern;

import Shipping.shipment;
import Shipping.Couriers_Factory.Courier;
import java.time.LocalDate;

public class shipment_director {

    private shipment_builder director;

    public void setshipment(shipment_builder sb) {
        director = sb;
    }

    public shipment getshipment() {
        return director.getShipment();
    }

    public void construct_shipment(
            int merchantId,
            int customerId,
            String customerEmail,
            String senderName,
            String receiverName,
            String deliveryAddress,
            double weight,
            double distance,
            String description,
            LocalDate deliveryDate,
            int deliveryDays,
            String status,
            Courier courier,
            float cost,
            String shippingType,
            boolean fragile,
            boolean insurance,
            String serviceDescription
    ) {

        if (director == null) {
            throw new IllegalArgumentException("Please set builder.");
        }

        director.create_new_shipment();

        // Basic information
        director.build_marchent_id(merchantId);
        director.build_customer_id(customerId);
        director.build_customer_mail(customerEmail);

        // Parcel information
        director.build_sender_name(senderName);
        director.build_reciever_name(receiverName);
        director.build_delivery_address(deliveryAddress);
        director.build_weight(weight);
        director.build_distance(distance);
        director.build_description(description);

        // Delivery information
        director.build_delivery_date(deliveryDate);
        director.build_delivery_days(deliveryDays);
        director.build_status(status);

        // Shipping information
        director.build_courier(courier);
        director.build_cost(cost);
        director.build_shipping_type(shippingType);
        director.build_fragile(fragile);
        director.build_insurance(insurance);
        director.build_service_description(serviceDescription);
    }
}