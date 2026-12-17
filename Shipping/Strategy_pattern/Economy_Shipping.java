package Shipping.Strategy_pattern;

public class Economy_Shipping implements Shipping_Strategy {
    @Override
    public double Calculate_Price(double weight, double distance){
        double price  = 20 + (weight * 8 )+ (distance * 0.5);
        return price;
    }
    public  int Delivery_days (){
        return 6 ;
    }

}
