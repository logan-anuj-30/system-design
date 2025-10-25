package DesignPattern.Behaviour.Observer;


import java.util.ArrayList;
import java.util.List;

class Stock {
    String stockName;
    Double stockPrice;

    public Stock(String stockName, Double stockPrice) {
        this.stockName = stockName;
        this.stockPrice = stockPrice;
    }

    @Override
    public String toString() {
        return "Stock {" +
                "stockName='" + stockName + '\'' +
                ", stockPrice=" + stockPrice +
                '}';
    }
}

interface Observer {
    void receiveChanges(Stock stock);
}

interface Subject {
    void notifyObservers(Stock stock);

    void attach(Observer observer);

    void detach(Observer observer);
}

class StockSubject implements Subject {

    private final List<Observer> observerList = new ArrayList<>();

    @Override
    public void notifyObservers(Stock stock) {
        observerList.forEach(observer -> observer.receiveChanges(stock));
    }

    @Override
    public void attach(Observer observer) {
        observerList.add(observer);
    }

    @Override
    public void detach(Observer observer) {
        observerList.remove(observer);
    }
}


class WebApp implements Observer {

    @Override
    public void receiveChanges(Stock stock) {
        System.out.println("Web: " + stock);
    }
}

class MobileApp implements Observer {

    @Override
    public void receiveChanges(Stock stock) {
        System.out.println("Mobile: " + stock);
    }
}

public class Main {
    public static void main(String[] args) {
        StockSubject stockSubject = new StockSubject();
        stockSubject.attach(new WebApp());
        stockSubject.attach(new MobileApp());

        Stock s1 = new Stock("amex", 100.0);
        Stock s2 = new Stock("gs", 20.0);

        stockSubject.notifyObservers(s1);
        stockSubject.notifyObservers(s2);
    }
}
