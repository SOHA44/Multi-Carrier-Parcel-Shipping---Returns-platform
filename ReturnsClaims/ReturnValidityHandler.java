package ReturnsClaims;

import Shipping.shipment_dao;
import Shipping.shipment;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

public class ReturnValidityHandler extends RequestHandler {

    private final shipment_dao shipmentDAO;

    public ReturnValidityHandler(shipment_dao shipmentDAO) {
        this.shipmentDAO = shipmentDAO;
    }

    @Override
    public String handle(String trackingNumber, String reason, String description) {
        if (reason == null || reason.trim().isEmpty()) {
            return "Return reason cannot be empty.";
        }

        shipment shipment = shipmentDAO.getShipmentByTrackingNumber(trackingNumber);
        if (shipment == null)
        {
            return "Shipment does not exist!";
        }

        LocalDate deliveryDate = shipment.getDeliveryDate();
        if (deliveryDate == null)
        {
            return "Shipment delivery date is unavailable.";
        }

       LocalDate today = LocalDate.now(ZoneId.of("Africa/Cairo"));
//        if (deliveryDate.isAfter(today))
//        {
//            return "Shipment Delivery Date has not arrived yet.";
//        }

        long daysSinceDelivery = ChronoUnit.DAYS.between(deliveryDate, today);
        if (daysSinceDelivery > 14) {
            return "Return period has expired. Returns are allowed within 14 days of delivery.";
        }

        return passToNext(trackingNumber, reason, description);
    }
}
