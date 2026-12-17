package Shipping.Strategy_pattern;

import Shipping.Couriers_Factory.Courier;
import Shipping.shipment;

public class Shipping_Context {
    private Shipping_Strategy shipping_strategy;
    private Courier c ;
    public Shipping_Context(Shipping_Strategy shipping_strategy){
        this.shipping_strategy=shipping_strategy;
    }
    public void set_shipping_strategy(Shipping_Strategy shipping){
        this.shipping_strategy=shipping;
    }
    //to get the price from shipment
    public double get_calculated_price (shipment s){
       double price =  shipping_strategy.Calculate_Price(s.getWeight(),s.getDistance(),c);
        return price;
    }
    public int get_delivery_days (){
        return shipping_strategy.Delivery_days();
    }
}
