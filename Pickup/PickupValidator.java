package Pickup;

import java.time.LocalDateTime;

public class PickupValidator {

    public static final int MAX_PICKUPS_PER_HOUR = 3;

    private PickupDAO dao;

    public PickupValidator(PickupDAO dao) {
        this.dao = dao;
    }

    public void validateNew(Pickup pickup) {
        validateShipment(pickup.getShipmentId());
        validateAddress(pickup.getPickupAddress());
        validateTime(pickup.getPickupTime());
        validateCapacity(pickup.getPickupTime(), -1);
    }

    public void validateReschedule(Pickup pickup, LocalDateTime newTime) {
        validateTime(newTime);
        validateCapacity(newTime, pickup.getId());
    }

    private void validateAddress(String address) {
        if (address == null || address.isBlank()) {
            throw new PickupValidationException("Pickup address is required");
        }
    }

    private void validateTime(LocalDateTime time) {
        if (time == null || time.isBefore(LocalDateTime.now())) {
            throw new PickupValidationException("Pickup time must be in the future");
        }
    }

    private void validateShipment(int shipmentId) {
        if (!dao.shipmentExists(shipmentId)) {
            throw new PickupValidationException("Shipment #" + shipmentId + " does not exist");
        }
        for (Pickup p : dao.findAll()) {
            boolean active = p.getStatus().equals("SCHEDULED") || p.getStatus().equals("CONFIRMED");
            if (p.getShipmentId() == shipmentId && active) {
                throw new PickupValidationException(
                        "Shipment #" + shipmentId + " already has an active pickup (#" + p.getId() + ")");
            }
        }
    }


    private void validateCapacity(LocalDateTime time, int ignoreId) {
        LocalDateTime hour = time.withMinute(0).withSecond(0).withNano(0);
        int count = 0;
        for (Pickup p : dao.findAll()) {
            boolean active = p.getStatus().equals("SCHEDULED") || p.getStatus().equals("CONFIRMED");
            boolean sameHour = p.getPickupTime().withMinute(0).withSecond(0).withNano(0).equals(hour);
            if (active && sameHour && p.getId() != ignoreId) {
                count++;
            }
        }
        if (count >= MAX_PICKUPS_PER_HOUR) {
            throw new PickupValidationException("This hour is full (max " + MAX_PICKUPS_PER_HOUR + " pickups)");
        }
    }
}