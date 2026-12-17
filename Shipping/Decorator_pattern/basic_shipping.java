package Shipping.Decorator_pattern;

import Shipping.Couriers_Factory.Courier;
import Shipping.Strategy_pattern.Shipping_Strategy;

public class basic_shipping implements Shipping_Services {
    private Shipping_Strategy shipping_strategy;
    private Courier c ;
    private double weight;
    private double distance;
    public basic_shipping(Shipping_Strategy shipping_strategy, double weight, double distance, Courier c ){
        this.shipping_strategy=shipping_strategy;
        this.weight=weight;
        this.distance=distance;
        this.c=c;
    }
    @Override
    public double get_cost() {
        return shipping_strategy.Calculate_Price(weight,distance,c);
    }
    @Override
    public String get_description(){
        return "Basic Shipping";
    }
}
