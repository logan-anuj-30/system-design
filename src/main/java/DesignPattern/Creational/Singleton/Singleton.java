package DesignPattern.Creational.Singleton;



public class Singleton {

    private static Singleton singleton;
    private static int x;

    private Singleton() {
        x = 20;
    }

    public static int getX() {
        return x;
    }

    public static Object getInstance() {
        // Suppose that single is not initialized. Then, thread A sees that single==null and enters the synchronized block and begins to execute:
        // If a second thread, thread B, takes over in the middle of this call and helper has not finished running the constructor,
        // then thread B may make calls on helper while its fields hold incorrect values.
        if (singleton == null) {
            synchronized (singleton) {
                if (singleton == null) {
                    //  singleton = new Singleton() is not atomic:
                    // Memory for Singleton is allocated.
                    // singleton reference is assigned (so other threads can see it!).
                    // The constructor runs, initializing fields.
                    singleton = new Singleton();

                    // So after the refrence is assigned, but before the constructor is executed, other thread can read the value of x as 0 instead of 20
                }
            }
        }
        return singleton;
    }
}
