package Shipping.Decorator_pattern;

public class Fragile_Service extends Shipping_Decorator {
    public Fragile_Service(Shipping_Services shipping_services){
        super(shipping_services);
    }
    @Override
    public double get_cost() {
        return super.get_cost()+15;
    }
    @Override
    public String get_description(){
        return super.get_description()+ "With Fragile Handling";
    }
}
