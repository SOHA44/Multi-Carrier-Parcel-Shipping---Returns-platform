package Shipping.Couriers_Factory;
public class FedEx implements Courier{

    @Override
    public void shipparcel() {
        System.out.println("shipping parcel using FedEx ");
    }
    @Override
    public String get_courier_name(){
        return "FedEx";
    }
}
