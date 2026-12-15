
package Tracking;

import Shipping.shipment;
import Shipping.shipment_dao;

import java.util.List;

public class TrackingServiceImpl implements TrackingService {

    private final shipment_dao shipmentDao = new shipment_dao();

    @Override
    public shipment trackShipment(String trackingNumber) {
        return shipmentDao.getShipmentByTrackingNumber(trackingNumber);
    }

    @Override
    public List<TrackingEvent> getTrackingHistory(int shipmentId) {
        return shipmentDao.getTrackingHistory(shipmentId);
    }

    @Override
    public List<shipment> getAccessibleShipments() {
        return shipmentDao.getAllShipments();
    }
}
