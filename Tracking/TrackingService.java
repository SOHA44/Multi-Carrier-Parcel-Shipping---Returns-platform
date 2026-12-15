
package Tracking;

import Shipping.shipment;
import java.util.List;

public interface TrackingService {

    // Search for a shipment using its tracking number
    shipment trackShipment(String trackingNumber);

    // Get the tracking history of a shipment
    List<TrackingEvent> getTrackingHistory(int shipmentId);

    // Get shipments accessible to the current user
    List<shipment> getAccessibleShipments();
}
