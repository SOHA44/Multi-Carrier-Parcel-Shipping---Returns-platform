package ReturnsClaims;

import Shipping.shipment_dao;
import Users.Session;
import Users.User;

public class CustomerIdentityHandler extends RequestHandler {

    private final shipment_dao shipmentDAO;

    public CustomerIdentityHandler(shipment_dao shipmentDAO) {
        this.shipmentDAO = shipmentDAO;
    }

    @Override
    public String handle(String trackingNumber, String requestType, String description) {

        User currentUser = Session.get();
        if (currentUser == null) {
            return "Please login first.";
        }

        String shipmentCustEmail = shipmentDAO.getCustomerEmail(trackingNumber);

        if (shipmentCustEmail == null || shipmentCustEmail.isBlank()) {
            return "Customer email is not available for this shipment.";
        }

        if (!shipmentCustEmail.trim().equalsIgnoreCase(currentUser.getEmail().trim())) {

            return "Sorry! this shipment is not assigned to you";
        }

        return passToNext(trackingNumber, requestType, description);
    }
}
