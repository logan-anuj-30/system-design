package Multithread.BlockingQueue;


import java.util.ArrayList;
import java.util.List;

class BlockingQueue {
    final List<Integer> list;
    int max;

    BlockingQueue(int size) {
        list = new ArrayList<>(size);
        max = size;
    }

    public boolean put(Integer value) {
        synchronized (list) {
            if (list.size() == max) {
                try {
                    System.out.println("Queue is Full");
                    list.wait();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            System.out.println("Producing: "+value);
            list.add(value);
            list.notifyAll();
            return true;
        }
    }

    public Integer get() {
        synchronized (list) {
            if (list.size() == 0) {
                try {
                    System.out.println("Queue is empty");
                    list.wait();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
            list.notifyAll();
            int v = list.remove(0);
            System.out.println("Consuming: "+v);
            return v;
        }
    }
}

public class Main {
    public static void main(String[] args) {
        BlockingQueue queue = new BlockingQueue(5);
        new Thread(() -> {
            for (int i = 0; i < 100; i++) {
                queue.put(i);
            }
            queue.put(-1);
        }).start();

        while(true){
           new Thread(()->{
                int val = queue.get();
                if(val == -1){
                    System.exit(0);
                }
            }).start();
        }
    }
}
