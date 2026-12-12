package Pickup;

import Users.Session;

import java.time.LocalDateTime;
import java.util.List;

public class PickupManager {

    private PickupDAO pickupDAO = new PickupDAO();
    private PickupAuditDAO auditDAO = new PickupAuditDAO();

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
}