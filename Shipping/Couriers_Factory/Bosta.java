package Shipping.Couriers_Factory;

public class Bosta implements Courier{
    @Override
    public void shipparcel() {
        System.out.println("shipping parcel using Bosta");
    }
    @Override
    public String get_courier_name(){
        return "Bosta";
    }
}
