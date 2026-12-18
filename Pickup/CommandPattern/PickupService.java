package Pickup.CommandPattern;

import Pickup.*;
import Users.Session;
import Users.User;
import Users.UserRole;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class PickupService {

    public static final int MAX_PICKUPS_PER_STAFF_PER_DAY = 5;

    private PickupDAO pickupDAO = new PickupDAO();
    private PickupAuditDAO auditDAO = new PickupAuditDAO();
    private DispatchDAO dispatchDAO = new DispatchDAO();

    private PickupValidator validator = new PickupValidator(pickupDAO);

    public Pickup findPickup(int id) {
        return pickupDAO.findById(id);
    }

    public List<Pickup> getAllPickups() {
        return pickupDAO.findAll();
    }

    public List<PickupDAO.ShipmentOption> getShipmentOptions() {
        List<PickupDAO.ShipmentOption> all = pickupDAO.findShipmentOptions();
        User current = Session.get();
        if (current == null || current.getRole() == UserRole.ADMIN) {
            return all;
        }
        Map<Integer, Dispatch> assigned = dispatchDAO.findAll();
        return all.stream().filter(o -> {
            Dispatch d = assigned.get(o.id());
            return d == null || d.getStaffId() == current.getId();
        }).toList();
    }

    public java.util.Map<Integer, String> getPickupStatusByShipment() {
        return pickupDAO.findPickupStatusByShipment();
    }

    public void logAction(int pickupId, String action) {
        Pickup p = pickupDAO.findById(pickupId);
        logAction(pickupId, p == null ? 0 : p.getShipmentId(), action);
    }

    private void logAction(int pickupId, int shipmentId, String action) {
        String user = (Session.get() != null) ? Session.get().getFullName() : "system";
        auditDAO.add(pickupId, shipmentId, action, user);
    }

    public List<PickupAuditDAO.AuditEntry> getAuditHistory() {
        return auditDAO.findAll();
    }

    public List<DispatchDAO.StaffMember> getDispatchStaff() {
        return dispatchDAO.findStaff();
    }

    public Map<Integer, Dispatch> getAssignments() {
        return dispatchDAO.findAll();
    }

    public void assignShipment(int shipmentId, DispatchDAO.StaffMember staff) {
        User current = Session.get();
        if (current == null || current.getRole() != UserRole.ADMIN) {
            throw new PickupValidationException("Only an admin can assign dispatchers");
        }
        if (!pickupDAO.shipmentExists(shipmentId)) {
            throw new PickupValidationException("Shipment #" + shipmentId + " does not exist");
        }
        for (Pickup p : pickupDAO.findAll()) {
            if (p.getShipmentId() != shipmentId) {
                continue;
            }
            if (p.getStatus().equals("COMPLETED")) {
                throw new PickupValidationException("Shipment #" + shipmentId + " was already picked up");
            }
            if (p.getStatus().equals("SCHEDULED") || p.getStatus().equals("CONFIRMED")) {
                checkStaffCapacity(staff.id(), staff.name(), p.getPickupTime().toLocalDate(), p.getId());
            }
        }
        dispatchDAO.save(new Dispatch(shipmentId, staff.id(), staff.name()));
        logAction(0, shipmentId, "ASSIGN to " + staff.name());
    }

    private void checkStaffCapacity(int staffId, String staffName, java.time.LocalDate day, int ignorePickupId) {
        int count = dispatchDAO.countActiveForStaffOnDay(staffId, day.toString(), ignorePickupId);
        if (count >= MAX_PICKUPS_PER_STAFF_PER_DAY) {
            throw new PickupValidationException(
                    staffName + " already has " + MAX_PICKUPS_PER_STAFF_PER_DAY + " pickups that day");
        }
    }

    public List<DispatchDAO.StaffMember> getAssignableStaff() {
        return dispatchDAO.findStaff();
    }

    private Pickup requirePickup(int pickupId) {
        Pickup pickup = pickupDAO.findById(pickupId);
        if (pickup == null) {
            throw new PickupValidationException("Pickup not found");
        }
        return pickup;
    }


    private void requireResponsible(int shipmentId) {
        User current = Session.get();
        if (current != null && current.getRole() == UserRole.ADMIN) {
            return;
        }
        Dispatch d = dispatchDAO.findAll().get(shipmentId);
        if (d != null && (current == null || d.getStaffId() != current.getId())) {
            throw new PickupValidationException("Shipment #" + shipmentId + " is assigned to "
                    + d.getStaffName() + ". Only " + d.getStaffName() + " or an admin can handle it");
        }
    }

    private Pickup requireEditablePickup(int pickupId) {
        Pickup pickup = requirePickup(pickupId);
        requireResponsible(pickup.getShipmentId());
        return pickup;
    }

    private void checkAssigneeCapacity(int shipmentId, java.time.LocalDate day, int ignorePickupId) {
        Dispatch d = dispatchDAO.findAll().get(shipmentId);
        if (d != null) {
            checkStaffCapacity(d.getStaffId(), d.getStaffName(), day, ignorePickupId);
        }
    }

    public void schedulePickup(Pickup pickup) {
        requireResponsible(pickup.getShipmentId());
        validator.validateNew(pickup);
        checkAssigneeCapacity(pickup.getShipmentId(), pickup.getPickupTime().toLocalDate(), -1);
        pickupDAO.save(pickup);
        pickup.setStatus("SCHEDULED");
        pickupDAO.update(pickup);
        logAction(pickup.getId(), "SCHEDULE");
    }

    public void confirmPickup(int pickupId) {
        Pickup pickup = requireEditablePickup(pickupId);
        if (pickup.getStatus().equals("CANCELLED")) {
            throw new PickupValidationException("Cannot confirm a cancelled pickup");
        }
        if (pickup.getStatus().equals("CONFIRMED")) {
            throw new PickupValidationException("Pickup is already confirmed");
        }
        if (!pickup.getStatus().equals("SCHEDULED")) {
            throw new PickupValidationException("Only scheduled pickups can be confirmed");
        }
        pickup.setStatus("CONFIRMED");
        pickupDAO.update(pickup);
        logAction(pickupId, "CONFIRM");
    }

    public void reschedulePickup(int pickupId, LocalDateTime newTime) {
        Pickup pickup = requireEditablePickup(pickupId);
        if (pickup.getStatus().equals("CANCELLED")) {
            throw new PickupValidationException("Cannot reschedule a cancelled pickup");
        }
        if (pickup.getStatus().equals("COMPLETED")) {
            throw new PickupValidationException("Cannot reschedule a completed pickup");
        }
        validator.validateReschedule(pickup, newTime);
        checkAssigneeCapacity(pickup.getShipmentId(), newTime.toLocalDate(), pickup.getId());
        pickup.setPickupTime(newTime);
        if (pickup.getStatus().equals("CONFIRMED")) {
            pickup.setStatus("SCHEDULED");
        }
        pickupDAO.update(pickup);
        logAction(pickupId, "RESCHEDULE");
    }

    public void cancelPickup(int pickupId) {
        Pickup pickup = requireEditablePickup(pickupId);
        if (pickup.getStatus().equals("CANCELLED")) {
            throw new PickupValidationException("Pickup is already cancelled");
        }
        if (pickup.getStatus().equals("COMPLETED")) {
            throw new PickupValidationException("Cannot cancel a completed pickup");
        }
        pickup.setStatus("CANCELLED");
        pickupDAO.update(pickup);
        logAction(pickupId, "CANCEL");
    }

    public void completePickup(int pickupId) {
        Pickup pickup = requireEditablePickup(pickupId);
        if (pickup.getStatus().equals("CANCELLED")) {
            throw new PickupValidationException("Cannot complete a cancelled pickup");
        }
        if (pickup.getStatus().equals("COMPLETED")) {
            throw new PickupValidationException("Pickup is already completed");
        }
        if (!pickup.getStatus().equals("CONFIRMED")) {
            throw new PickupValidationException("Only confirmed pickups can be completed");
        }
        pickup.setStatus("COMPLETED");
        pickupDAO.complete(pickup);
        logAction(pickupId, "COMPLETE");
    }
}