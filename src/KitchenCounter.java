import java.util.LinkedList;
import java.util.Queue;

public class KitchenCounter {
    private final Queue<Integer> orders = new LinkedList<>();   // shared resource
    private static final int CAPACITY = 2;                      // counter holds 2 orders

    // Producer side
    synchronized void place(int order) throws InterruptedException {
        while (orders.size() == CAPACITY) {
            wait();                 // counter full: chef waits
        }
        orders.add(order);
        System.out.println("Chef prepared order " + order);
        notifyAll();                // wake the rider
    }

    // Consumer side
    synchronized void pickUp() throws InterruptedException {
        while (orders.isEmpty()) {
            wait();                 // nothing ready: rider waits
        }
        System.out.println("Rider picked up order " + orders.remove());
        notifyAll();                // wake the chef
    }

    public static void main(String[] args) {
        KitchenCounter counter = new KitchenCounter();

        Thread chef = new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++) counter.place(i);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread rider = new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++) {
                    Thread.sleep(200);
                    counter.pickUp();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        chef.start();
        rider.start();
    }
}
