package Tracking;
import Shipping.shipment;
import Shipping.shipment_dao;
import Users.Session;
import Users.User;
import Users.UserRole;
import Users.UserPermission;
import Users.PermissionService;
import java.util.ArrayList;
import java.util.List;

public class TrackingProxy implements TrackingService {

    private final TrackingService trackingService =
            new TrackingServiceImpl();

    private final shipment_dao shipmentDao =
            new shipment_dao();

    // Check authentication
    private User checkAuthentication() {

        User user = Session.get();

        if (user == null) {
            throw new SecurityException(
                    "Please login first to track shipments."
            );
        }

        return user;
    }

    // Check permission to view all shipments
    private boolean canViewAllShipments(User user) {

        return PermissionService.can(
                user,
                UserPermission.VIEW_ALL_SHIPMENTS
        );
    }

    // Check whether shipment belongs to current user
    private boolean isShipmentOwner(User user, shipment s) {

        if (user.getRole() == UserRole.CUSTOMER) {
            return s.getCustomer_id() == user.getId();
        }

        if (user.getRole() == UserRole.MERCHANT) {
            return s.getUserId() == user.getId();
        }

        return false;
    }

    // Check shipment access
    private void checkShipmentPermission(User user, shipment s) {

        if (s == null) {
            throw new IllegalArgumentException(
                    "Shipment not found."
            );
        }

        if (canViewAllShipments(user)) {
            return;
        }

        if (PermissionService.can(
                user,
                UserPermission.TRACK_OWN_SHIPMENT
        )) {

            if (isShipmentOwner(user, s)) {
                return;
            }

            throw new SecurityException(
                    "You are not allowed to track this shipment."
            );
        }

        throw new SecurityException(
                "You do not have permission to track shipments."
        );
    }

    @Override
    public shipment trackShipment(String trackingNumber) {

        User user = checkAuthentication();

        if (trackingNumber == null || trackingNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Please enter a valid tracking number."
            );
        }

        if (!canViewAllShipments(user) &&
                !PermissionService.can(
                        user,
                        UserPermission.TRACK_OWN_SHIPMENT
                )) {

            throw new SecurityException(
                    "You do not have permission to track shipments."
            );
        }

        shipment s = trackingService.trackShipment(
                trackingNumber.trim()
        );

        checkShipmentPermission(user, s);

        return s;
    }

    @Override
    public List<TrackingEvent> getTrackingHistory(int shipmentId) {

        User user = checkAuthentication();

        shipment s = shipmentDao.getShipmentById(shipmentId);

        checkShipmentPermission(user, s);

        return trackingService.getTrackingHistory(shipmentId);
    }

    @Override
    public List<shipment> getAccessibleShipments() {

        User user = checkAuthentication();

        List<shipment> allShipments =
                trackingService.getAccessibleShipments();

        if (canViewAllShipments(user)) {
            return allShipments;
        }

        if (!PermissionService.can(
                user,
                UserPermission.TRACK_OWN_SHIPMENT
        )) {
            throw new SecurityException(
                    "You do not have permission to view shipments."
            );
        }

        List<shipment> accessibleShipments = new ArrayList<>();

        for (shipment s : allShipments) {

            if (isShipmentOwner(user, s)) {
                accessibleShipments.add(s);
            }
        }

        return accessibleShipments;
    }
}
