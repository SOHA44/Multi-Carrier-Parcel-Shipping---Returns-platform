package Shipping.Couriers_Factory;
public class DHL implements Courier{
    @Override
    public void shipparcel() {
        System.out.println("shipping parcel using DHL");
    }
    @Override
    public String get_courier_name(){
        return "DHL";
    }
}
