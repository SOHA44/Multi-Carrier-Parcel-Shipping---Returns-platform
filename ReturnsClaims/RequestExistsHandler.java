package ReturnsClaims;

import Shipping.shipment_dao;


public class RequestExistsHandler extends RequestHandler {

    private final shipment_dao shipmentDAO;

    public RequestExistsHandler(shipment_dao shipmentDAO) {
        this.shipmentDAO = shipmentDAO;
    }

    @Override
    public String handle(String trackingNumber, String reason, String description) {

        if (shipmentDAO.hasReturnRequest(trackingNumber)) {
            return "A return request already exists for this shipment.";
        }

        return passToNext(trackingNumber, reason, description);
    }
}
