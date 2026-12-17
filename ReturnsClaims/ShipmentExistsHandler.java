package ReturnsClaims;

import Shipping.shipment_dao;

public class ShipmentExistsHandler extends RequestHandler {

    private final shipment_dao shipmentDAO;

    public ShipmentExistsHandler(shipment_dao shipmentDAO) {
        this.shipmentDAO = shipmentDAO;
    }

    @Override
    public String handle(String trackingNumber, String requestType, String description) {
        if (trackingNumber == null || trackingNumber.trim().isEmpty()) {
            return "Tracking Number cannot be empty.";
        }
        if (shipmentDAO.getShipmentByTrackingNumber(trackingNumber.trim()) == null) {
            return "Shipment does not exist!";
        }

        return passToNext(trackingNumber.trim(), requestType, description);
    }
}
