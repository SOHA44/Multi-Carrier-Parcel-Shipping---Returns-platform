package Shipping.Strategy_pattern;

public class Express_Shipping implements Shipping_Strategy {
    @Override
    public double Calculate_Price(double weight, double distance){
        double price  = 40 + (weight * 12 )+ (distance * 1.0);
        return price;
    }
    public  int Delivery_days (){
        return 1 ;
    }
}
