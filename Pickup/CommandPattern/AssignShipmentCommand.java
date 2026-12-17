package Pickup.CommandPattern;

import Pickup.DispatchDAO;

public class AssignShipmentCommand implements PickupCommand {
    private PickupService receiver;
    private int shipmentId;
    private DispatchDAO.StaffMember staff;

    public AssignShipmentCommand(PickupService receiver, int shipmentId, DispatchDAO.StaffMember staff) {
        this.receiver = receiver;
        this.shipmentId = shipmentId;
        this.staff = staff;
    }

    @Override
    public void execute() {
        receiver.assignShipment(shipmentId, staff);
    }
}