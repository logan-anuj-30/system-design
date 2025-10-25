package Multithread.OddEvenZero;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

class OddEvenZero {
    int max;
    int current = 1;
    boolean isZero = true;
    Lock lock;

    OddEvenZero(int max) {
        this.max = max;
        lock = new ReentrantLock();
    }

    public void printOdd() throws InterruptedException {
        while (current < max) {
            lock.lock();
            if (isZero) {
            } else if (current % 2 == 1) {
                System.out.println(current);
                current += 1;
                this.isZero = true;
            }
            lock.unlock();
        }
    }

    public void printEven() throws InterruptedException {
        while (current < max) {
            lock.lock();
            if (isZero) {

            } else if (current % 2 == 0) {
                System.out.println(current);
                current += 1;
                this.isZero = true;
            }
            lock.unlock();
        }

    }

    public void printZero() throws InterruptedException {
        while (current < max) {
            lock.lock();
            if (isZero) {
                System.out.println("0");
                this.isZero = false;
            }
            lock.unlock();
        }
    }
}


public class Main {
    public static void main(String[] args) {
        OddEvenZero oddEven = new OddEvenZero(99);
        Lock lock = new ReentrantLock();
        Thread odd = new Thread(() -> {
            try {
                oddEven.printOdd();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

        Thread even = new Thread(() -> {
            try {
                oddEven.printEven();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

        Thread zero = new Thread(() -> {
            try {
                oddEven.printZero();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        odd.start();
        even.start();
        zero.start();
    }

}
