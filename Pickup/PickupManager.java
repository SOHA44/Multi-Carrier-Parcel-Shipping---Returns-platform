package Pickup;

import Users.Session;
import Users.User;
import Users.UserRole;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class PickupManager {

    public static final int MAX_PICKUPS_PER_STAFF_PER_DAY = 2;

    private PickupDAO pickupDAO = new PickupDAO();
    private PickupAuditDAO auditDAO = new PickupAuditDAO();
    private DispatchDAO dispatchDAO = new DispatchDAO();

    private PickupValidator validator = new PickupValidator(pickupDAO);

    public void addPickup(Pickup pickup) {
        validator.validateNew(pickup);
        pickupDAO.save(pickup);
    }

    public void validateReschedule(Pickup pickup,LocalDateTime newTime) {
        validator.validateReschedule(pickup, newTime);
    }

    public void updatePickup(Pickup pickup) {
        pickupDAO.update(pickup);
    }

    public Pickup findPickup(int id) {
        return pickupDAO.findById(id);
    }

    public List<Pickup> getAllPickups() {
        return pickupDAO.findAll();
    }

    public void logAction(int pickupId, String action) {
        String user = (Session.get() != null) ? Session.get().getFullName() : "system";
        auditDAO.add(pickupId, action, user);
    }

    public List<PickupAuditDAO.AuditEntry> getAuditHistory() {
        return auditDAO.findAll();
    }


    public void executeCommand(PickupCommand command) {
        command.execute();
    }

    public List<DispatchDAO.StaffMember> getDispatchStaff() {
        return dispatchDAO.findStaff();
    }

    public Map<Integer, Dispatch> getAssignments() {
        return dispatchDAO.findAll();
    }

    public void assignPickup(Pickup pickup, DispatchDAO.StaffMember staff) {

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
    }

    public List<DispatchDAO.StaffMember> getAssignableStaff() {
        return dispatchDAO.findStaff();
    }
}