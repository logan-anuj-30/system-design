package DesignPattern.Behaviour.state;

// It allows an object to alter its behavior when its internal state changes, making the object appear to change its class.
// This pattern helps in avoiding complex conditional logic that would otherwise be scattered across the code.

// Instead of using large if-else or switch-case blocks to handle different states, the behavior is encapsulated into state classes.
// The context delegates behavior to the current state object.

// State Interface: Defines the common behavior for all states.
// Concrete States: Implement the behavior for each state.
// Context: Maintains a reference to the current state and delegates requests to the current state object.


interface TrafficLightState {
    void handleState(TrafficLightContext context);
}

class RedLight implements TrafficLightState{

    @Override
    public void handleState(TrafficLightContext context) {
        context.setState(new YellowLight());
        System.out.println("Cars need to stop");
    }
}

class GreenLight implements TrafficLightState{

    @Override
    public void handleState(TrafficLightContext context) {
        context.setState(new RedLight());
        System.out.println("Cars can go");
    }
}

class YellowLight implements TrafficLightState{

    @Override
    public void handleState(TrafficLightContext context) {
        context.setState(new GreenLight());
        System.out.println("Cars can ready to go");
    }
}

class TrafficLightContext {
    private TrafficLightState currentState;

    public TrafficLightContext() {
        // Default initial state
        currentState = new RedLight();
    }

    public void setState(TrafficLightState state) {
        this.currentState = state;
    }

    public void changeLight() {
        currentState.handleState(this);
    }
}


public class Main {

    public static void main(String[] args) {
        TrafficLightContext trafficLight = new TrafficLightContext();

        for (int i = 0; i < 6; i++) {  // Change the light multiple times
            trafficLight.changeLight();
            System.out.println();
        }
    }
}
