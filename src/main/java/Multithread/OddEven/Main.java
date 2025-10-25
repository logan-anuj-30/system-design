package Multithread.OddEven;


class OddEven {
    int max;
    int current = 0;

    OddEven(int max) {
        this.max = max;
    }

    public void printOdd() {
        while (current < max) {
            synchronized (this) {
                if (current % 2 == 1) {
                    System.out.println(current);
                    current += 1;
                        this.notify();

                } else {
                    try {
                        this.wait();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        }
    }

    public void printEven() {
        while (current < max) {
            synchronized (this) {
                if (current % 2 == 0) {
                    System.out.println(current);
                    current += 1;
                        this.notify();

                } else {
                    try {
                        this.wait();
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        }
    }
}

public class Main {
    public static void main(String[] args) {
        OddEven oddEven = new OddEven(99);
        Thread odd = new Thread(() -> oddEven.printOdd());
        Thread even = new Thread(() -> oddEven.printEven());
        odd.start();
        even.start();
    }

}
