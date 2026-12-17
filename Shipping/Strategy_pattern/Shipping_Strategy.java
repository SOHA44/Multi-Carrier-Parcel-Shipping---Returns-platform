package Shipping.Strategy_pattern;

import Shipping.Couriers_Factory.Courier;

public interface Shipping_Strategy {
    double Calculate_Price (double weight , double distance, Courier c );
    public  int Delivery_days ();
}
