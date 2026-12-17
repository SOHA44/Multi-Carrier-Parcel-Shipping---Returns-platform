package Shipping.Strategy_pattern;

public class Standard_Shipping implements Shipping_Strategy {
    @Override
    public double Calculate_Price(double weight, double distance){
        double price  = 30 + (weight * 10 )+ (distance * 0.7);
        return price;
    }
    public  int Delivery_days (){
        return 3 ;
    }
}
