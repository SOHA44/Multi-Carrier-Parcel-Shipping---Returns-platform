package Shipping ;
public class Shipping_Context {
    private Shipping_Strategy shipping_strategy;
    public Shipping_Context(Shipping_Strategy shipping_strategy){
        this.shipping_strategy=shipping_strategy;
    }
    public double get_calculated_price (double w, double d ){
       double price =  shipping_strategy.Calculate_Price(w, d);
        return price;
    }
    public int get_delivery_days (){
        return shipping_strategy.Delivery_days();
    }
}
