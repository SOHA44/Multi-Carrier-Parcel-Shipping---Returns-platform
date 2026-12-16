package Pickup;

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
        return pickupDAO.findShipmentOptions();
    }

    public java.util.Map<Integer, String> getPickupStatusByShipment() {
        return pickupDAO.findPickupStatusByShipment();
    }

    public void logAction(int pickupId, String action) {
        String user = (Session.get() != null) ? Session.get().getFullName() : "system";
        auditDAO.add(pickupId, action, user);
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

    public void assignPickup(int pickupId, DispatchDAO.StaffMember staff) {
        Pickup pickup = requirePickup(pickupId);
        if (pickup.getStatus().equals("CANCELLED")) {
            throw new PickupValidationException("Cannot assign a cancelled pickup");
        }
        if (!pickup.getStatus().equals("SCHEDULED") && !pickup.getStatus().equals("CONFIRMED")) {
            throw new PickupValidationException("Only scheduled or confirmed pickups can be assigned");
        }

        User current = Session.get();
        if (current == null || current.getRole() != UserRole.ADMIN) {
            throw new PickupValidationException("Only an admin can assign pickups");
        }

        int count = dispatchDAO.countActiveForStaffOnDay(
                staff.id(), pickup.getPickupTime().toLocalDate().toString(), pickup.getId());
        if (count >= MAX_PICKUPS_PER_STAFF_PER_DAY) {
            throw new PickupValidationException(
                    staff.name() + " already has " + MAX_PICKUPS_PER_STAFF_PER_DAY + " pickups that day");
        }
        dispatchDAO.save(new Dispatch(pickup.getId(), staff.id(), staff.name()));
        logAction(pickupId, "ASSIGN to " + staff.name());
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


    private Pickup requireEditablePickup(int pickupId) {
        Pickup pickup = requirePickup(pickupId);
        User current = Session.get();
        if (current != null && current.getRole() == UserRole.ADMIN) {
            return pickup;
        }
        Dispatch d = dispatchDAO.findAll().get(pickupId);
        if (d != null && (current == null || d.getStaffId() != current.getId())) {
            throw new PickupValidationException("Pickup #" + pickupId + " is assigned to "
                    + d.getStaffName() + ". Only " + d.getStaffName() + " or an admin can change it");
        }
        return pickup;
    }

    public void schedulePickup(Pickup pickup) {
        validator.validateNew(pickup);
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
        pickupDAO.update(pickup);
        logAction(pickupId, "COMPLETE");
    }
}