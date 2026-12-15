
package Tracking;

import Shipping.shipment;
import Shipping.shipment_dao;

import Users.Session;
import Users.User;
import Users.UserPermission;
import Users.PermissionService;

import java.util.ArrayList;
import java.util.List;

public class TrackingProxy implements TrackingService {

    private final TrackingService trackingService =
            new TrackingServiceImpl();

    private final shipment_dao shipmentDao =
            new shipment_dao();

    // Check that a user is logged in
    private User checkAuthentication() {

        User user = Session.get();

        if (user == null) {
            throw new SecurityException(
                    "Please login first to track shipments."
            );
        }

        return user;
    }

    // Check whether the user can view all shipments
    private boolean canViewAllShipments(User user) {

        return PermissionService.can(
                user,
                UserPermission.VIEW_ALL_SHIPMENTS
        );
    }

    // Check whether the user is allowed to view a shipment
    private void checkShipmentPermission(User user, shipment s) {

        if (s == null) {
            throw new IllegalArgumentException(
                    "Shipment not found."
            );
        }

        // Dispatch staff and Admin can view all shipments
        if (canViewAllShipments(user)) {
            return;
        }

        // Merchant and Customer can only view their own shipments
        if (PermissionService.can(
                user,
                UserPermission.TRACK_OWN_SHIPMENT
        )) {

            if (s.getUserId() == user.getId()) {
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

        shipment s = trackingService.trackShipment(trackingNumber);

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

    // Return only shipments that the current user is allowed to see
    @Override
    public List<shipment> getAccessibleShipments() {

        User user = checkAuthentication();

        List<shipment> allShipments =
                trackingService.getAccessibleShipments();

        // Admin and Dispatch Staff can see all shipments
        if (canViewAllShipments(user)) {
            return allShipments;
        }

        // Merchant and Customer can see their own shipments only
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
            if (s.getUserId() == user.getId()) {
                accessibleShipments.add(s);
            }
        }

        return accessibleShipments;
    }
}
