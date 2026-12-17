package ReturnsClaims;

import Shipping.shipment_dao;
import Shipping.shipment;
import java.time.LocalDate;
import java.time.ZoneId;

public class ClaimValidityHandler extends RequestHandler {

    private final shipment_dao shipmentDAO;

    public ClaimValidityHandler(shipment_dao shipmentDAO)
    {
        this.shipmentDAO = shipmentDAO;
    }

    @Override
    public String handle(String trackingNumber, String problemType, String description) {
        if (description == null || description.trim().isEmpty()) {
            return "Description cannot be empty!";
        }

        shipment s = shipmentDAO.getShipmentByTrackingNumber(trackingNumber);
        if (s == null)
        {
            return "Shipment does not exist!";
        }


        LocalDate deliveryDate = s.getDeliveryDate();
        if (deliveryDate == null)
        {
            return "Shipment delivery date is unavailable.";
        }

        LocalDate today = LocalDate.now(ZoneId.of("Africa/Cairo"));
//        if (deliveryDate.isAfter(today))
//        {
//            return "Shipment Delivery Date has not arrived yet.";
//        }
//
        return passToNext(trackingNumber, problemType, description);
    }
}
