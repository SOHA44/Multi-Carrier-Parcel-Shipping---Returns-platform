package ReturnsClaims;

import Shipping.shipment_dao;
import Users.Session;
import Users.User;
import java.sql.SQLException;
import java.util.List;

public class RequestsFacade {

    private final RequestDAO requestDAO;
    private final shipment_dao shipmentDAO;
    private final RequestHandler claimHandler;
    private final RequestHandler returnHandler;

    public RequestsFacade() {
        requestDAO = new RequestDAO();
        shipmentDAO = new shipment_dao();

        RequestHandler claimShipmentExists = new ShipmentExistsHandler(shipmentDAO);
        RequestHandler claimIdentity = new CustomerIdentityHandler(shipmentDAO);
        RequestHandler claimValidity = new ClaimValidityHandler(shipmentDAO);
        RequestHandler claimExists = new RequestExistsHandler(shipmentDAO);
        RequestHandler claimType = new ClaimTypeHandler();
        claimShipmentExists.setNext(claimExists);
        claimIdentity.setNext(claimExists);
        claimExists.setNext(claimValidity);
        claimValidity.setNext(claimType);
        claimHandler = claimShipmentExists;

        RequestHandler returnShipmentExists = new ShipmentExistsHandler(shipmentDAO);
        RequestHandler returnIdentity = new CustomerIdentityHandler(shipmentDAO);
        RequestHandler returnValidity = new ReturnValidityHandler(shipmentDAO);
        RequestHandler returnExists = new RequestExistsHandler(shipmentDAO);
        returnShipmentExists.setNext(returnExists);
        returnExists.setNext(returnIdentity);
        returnIdentity.setNext(returnValidity);
        returnHandler = returnShipmentExists;
    }


    public String submitReturn(ReturnService request) {
        if (request == null) {
            return "ERROR: Return request cannot be null.";
        }

        int userId;
        String customerEmail;
        userId = Session.get().getId();
        customerEmail = Session.get().getEmail();
        String trackingNumber = request.getShipmentTrackingNum();
        String validationError = returnHandler.handle(trackingNumber, request.getReason(), null);

        if (validationError != null) {
            return "ERROR: " + validationError;
        }

        boolean saved = requestDAO.addReturn(trackingNumber, userId, customerEmail, request.getReason());

        if (!saved) {
            return "ERROR: Failed to save return request.";
        }

        return "SUCCESS: Return request submitted successfully.";
    }

    public String submitClaim(ClaimService request) {
        if (request == null)
        {
            return "ERROR: Claim request cannot be null.";
        }

        int userId;
        String customerEmail;
        userId = Session.get().getId();
        customerEmail = Session.get().getEmail();

        String trackingNumber = request.getShipmentTrackingNum();

        String validationError = claimHandler.handle(trackingNumber, request.getProblemType(), request.getDescription());

        if (validationError != null) {
            return "ERROR: " + validationError;
        }

        boolean saved = requestDAO.addClaim(
                trackingNumber,
                userId,
                customerEmail,
                request.getProblemType(),
                request.getDescription()
        );

        if (!saved) {
            return "ERROR: Failed to save claim.";
        }

        return "SUCCESS: Claim submitted successfully.";
    }


    public List<RequestRecord> getAllCustomerRequests() throws SQLException {
        return requestDAO.getCustomerRequests(Session.get().getId());
    }


    public List<RequestRecord> getMerchantReturns(int merchantId) throws SQLException {
        return requestDAO.getMerchantReturns(merchantId);
    }

    public List<RequestRecord> getMerchantClaims(int merchantId) throws SQLException {
        return requestDAO.getMerchantClaims(merchantId);
    }

    public boolean updateReturnStatus(int returnId, int merchantId, String status) {
        return requestDAO.updateReturnStatus(returnId, merchantId, status);
    }

    public boolean updateClaimStatus(int claimId, int merchantId, String status) {
        return requestDAO.updateClaimStatus(
                claimId, merchantId, status
        );
    }


}
