package Shipping.Decorator_pattern;

public abstract class Shipping_Decorator implements Shipping_Services {
    Shipping_Services shipping_services;
    public Shipping_Decorator(Shipping_Services shipping_services){
        this. shipping_services=shipping_services;
    }
    @Override
    public double get_cost() {
        return shipping_services.get_cost();
    }
    @Override
    public String get_description(){
        return shipping_services.get_description();
    }
}
