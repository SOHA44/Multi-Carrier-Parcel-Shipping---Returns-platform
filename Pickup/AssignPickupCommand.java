package Pickup;

public class AssignPickupCommand implements PickupCommand {

    private final PickupManager manager;
    private final int pickupId;
    private final DispatchDAO.StaffMember staff;

    public AssignPickupCommand(PickupManager manager, int pickupId, DispatchDAO.StaffMember staff) {
        this.manager = manager;
        this.pickupId = pickupId;
        this.staff = staff;
    }

    @Override
    public void execute() {
        Pickup pickup = manager.findPickup(pickupId);

        if (pickup == null) {
            throw new PickupValidationException("Pickup not found");
        }
        if (pickup.getStatus().equals("CANCELLED")) {
            throw new PickupValidationException("Cannot assign a cancelled pickup");
        }
        if (!pickup.getStatus().equals("SCHEDULED") && !pickup.getStatus().equals("CONFIRMED")) {
            throw new PickupValidationException("Only scheduled or confirmed pickups can be assigned");
        }

        manager.assignPickup(pickup, staff);
        manager.logAction(pickupId, "ASSIGN to " + staff.name());
    }
}