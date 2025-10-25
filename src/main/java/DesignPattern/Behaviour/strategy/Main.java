package DesignPattern.Behaviour.strategy;


// Strategy interface
interface RouteStrategy {
    void calculateRoute(String start, String end);
}

// Concrete strategy 1
class FastestRoute implements RouteStrategy {
    public void calculateRoute(String start, String end) {
        System.out.println("Calculating fastest route from " + start + " to " + end);
    }
}

// Concrete strategy 2
class ShortestRoute implements RouteStrategy {
    public void calculateRoute(String start, String end) {
        System.out.println("Calculating shortest route from " + start + " to " + end);
    }
}

// Concrete strategy 3
class ScenicRoute implements RouteStrategy {
    public void calculateRoute(String start, String end) {
        System.out.println("Calculating scenic route from " + start + " to " + end);
    }
}

// Context
class NavigationApp {
    private RouteStrategy strategy;

    public void setRouteStrategy(RouteStrategy strategy) {
        this.strategy = strategy;
    }

    public void navigate(String start, String end) {
        if (strategy == null) {
            throw new IllegalStateException("No route strategy selected!");
        }
        strategy.calculateRoute(start, end);
    }
}

// Client
public class Main {
    public static void main(String[] args) {
        NavigationApp app = new NavigationApp();

        app.setRouteStrategy(new FastestRoute());
        app.navigate("Home", "Office");

        app.setRouteStrategy(new ShortestRoute());
        app.navigate("Home", "Office");

        app.setRouteStrategy(new ScenicRoute());
        app.navigate("Home", "Office");
    }
}
