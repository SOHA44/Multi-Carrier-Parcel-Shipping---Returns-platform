package Shipping.prototype_pattern;
import Shipping.shipment;

public class concretePrototype extends shipment_prototype{
    private shipment originalShipment;

    public concretePrototype(shipment originalShipment) {
        this.originalShipment = originalShipment;
    }

    // Copy Constructor
    public concretePrototype(concretePrototype prototype) {

        shipment source = prototype.originalShipment;
        shipment copiedShipment = new shipment();

        // Basic shipment information
        copiedShipment.setSenderName(source.getSenderName());
        copiedShipment.setRecieverName(source.getRecieverName());
        copiedShipment.setDeliveryAddress(source.getDeliveryAddress());
        copiedShipment.setWeight(source.getWeight());
        copiedShipment.setDistance(source.getDistance());
        copiedShipment.setDescription(source.getDescription());

        // Delivery information
        if (source.getDeliveryDate() != null) {
            copiedShipment.setDeliveryDate(source.getDeliveryDate());
        }

        if (source.getStatus() != null) {
            copiedShipment.setStatus(source.getStatus());
        }

        // Identification information
        copiedShipment.setId(source.getId());
        copiedShipment.setUserId(source.getUserId());
        copiedShipment.setTrackingNumber(source.getTrackingNumber());

        // Courier and shipping information
        copiedShipment.setCourier(source.getCourier());
        copiedShipment.setShipping(source.getShipping());
        copiedShipment.setCost(source.getCost());
        copiedShipment.setDeliveryDays(source.getDeliveryDays());

        if (source.getShippingType() != null) {
            copiedShipment.setShippingType(source.getShippingType());
        }

        // Additional services
        copiedShipment.setFragile(source.isFragile());
        copiedShipment.setInsurance(source.isInsurance());
        copiedShipment.setServiceDescription(source.getServiceDescription());

        // Customer information
        copiedShipment.setcustmoer_id(source.getCustomer_id());
        copiedShipment.setcustomer_email(source.getCustomer_email());

        this.originalShipment = copiedShipment;
    }

    @Override
    public shipment copy() {
        return new concretePrototype(this).originalShipment;
    }
}
