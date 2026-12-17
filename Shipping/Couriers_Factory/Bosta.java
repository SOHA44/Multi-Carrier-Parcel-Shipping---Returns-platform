package Shipping.Couriers_Factory;

public class Bosta implements Courier{
    @Override
    public void shipparcel() {
        System.out.println("shipping parcel using Bosta");
    }
    public int cost(){
        return 20;
    }
    @Override
    public String get_courier_name(){
        return "Bosta";
    }
}
