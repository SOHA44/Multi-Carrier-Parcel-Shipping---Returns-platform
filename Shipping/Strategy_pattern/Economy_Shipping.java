package Shipping.Strategy_pattern;

import Shipping.Couriers_Factory.Courier;

public class Economy_Shipping implements Shipping_Strategy {
    @Override
    public double Calculate_Price(double weight, double distance, Courier c){
        double price  =c.cost() + (weight * 8 )+ (distance * 0.5);
        return price;
    }
    public  int Delivery_days (){
        return 6 ;
    }

}
