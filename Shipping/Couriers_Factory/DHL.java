package Shipping.Couriers_Factory;
public class DHL implements Courier{
    @Override
    public void shipparcel() {
        System.out.println("shipping parcel using DHL");
    }
    @Override
    public int cost(){
        return 30;
    }
    @Override
    public String get_courier_name(){
        return "DHL";
    }
}
