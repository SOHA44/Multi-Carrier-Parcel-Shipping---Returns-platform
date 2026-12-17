package Shipping.Strategy_pattern;
public interface Shipping_Strategy {
    double Calculate_Price (double weight , double distance);
    public  int Delivery_days ();
}
