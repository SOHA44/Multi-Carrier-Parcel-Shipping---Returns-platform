package Shipping;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public class ConsolidatedShipment {
    private int id;
    private final List<shipment> parcels;
    private final double totalWeight;
    public ConsolidatedShipment(int id, List<shipment> parcels) {

        if (parcels == null || parcels.size() < 2) {
            throw new IllegalArgumentException("Select at least two parcels.");}
        this.id = id;
        this.parcels = new ArrayList<>(parcels);
        double weight = 0;
        for (shipment parcel : parcels) {
            weight += parcel.getWeight();
        }
        this.totalWeight = weight;
    }
    public int getId() {
        return id;
    }
    public List<shipment> getParcels() {
        return Collections.unmodifiableList(parcels);
    }
    public int getParcelCount() {
        return parcels.size();
    }
    public double getTotalWeight() {
        return totalWeight;
    }
}
