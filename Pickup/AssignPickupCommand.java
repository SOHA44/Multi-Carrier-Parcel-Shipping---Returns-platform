package Pickup;

public class AssignPickupCommand implements PickupCommand {
    private PickupService receiver;
    private int pickupId;
    private DispatchDAO.StaffMember staff;

    public AssignPickupCommand(PickupService receiver, int pickupId, DispatchDAO.StaffMember staff) {
        this.receiver = receiver;
        this.pickupId = pickupId;
        this.staff = staff;
    }

    @Override
    public void execute() {
        receiver.assignPickup(pickupId, staff);
    }
}