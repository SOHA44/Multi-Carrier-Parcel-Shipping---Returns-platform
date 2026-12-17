package Shipping.Decorator_pattern;

public class Insurance_Service extends Shipping_Decorator {
   public Insurance_Service(Shipping_Services shipping_services){
       super(shipping_services);
   }
    @Override
    public double get_cost() {
        return super.get_cost()+20;
    }
    @Override
    public String get_description(){
        return super.get_description()+ "With Insurance";
    }
}
