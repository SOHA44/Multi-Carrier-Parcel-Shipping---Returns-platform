package Shipping.Decorator_pattern;

import Shipping.Strategy_pattern.Shipping_Strategy;

public class basic_shipping implements Shipping_Services {
    private Shipping_Strategy shipping_strategy;
    private double weight;
    private double distance;
    public basic_shipping(  Shipping_Strategy shipping_strategy,  double weight,double distance){
        this.shipping_strategy=shipping_strategy;
        this.weight=weight;
        this.distance=distance;
    }
    @Override
    public double get_cost() {
        return shipping_strategy.Calculate_Price(weight,distance);
    }
    @Override
    public String get_description(){
        return "Basic Shipping";
    }
}
