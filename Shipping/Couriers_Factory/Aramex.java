package Shipping.Couriers_Factory;
public class Aramex implements Courier{

    @Override
    public void shipparcel() {
        System.out.println("shipping parcel using Aramex");
    }
    public int cost(){
        return 25;
    }
    @Override
    public String get_courier_name(){
        return "Aramex";
    }
}
