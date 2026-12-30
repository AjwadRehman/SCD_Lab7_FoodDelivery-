public class OrderThreads {

    // Task 1: calculates the food delivery bill
    static class BillThread extends Thread {
        private int total = 0;

        public void run() {
            int[] prices = {450, 300, 150};
            for (int price : prices) {
                total += price;
                System.out.println("Bill so far: Rs. " + total);
                try {
                    Thread.sleep(300);      // sleep: pause this thread for 300 ms
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }

    // Task 2: tracks the rider until told to stop
    static class TrackingThread extends Thread {
        private volatile boolean running = true;   // volatile: change is seen at once

        public void run() {
            while (running) {
                System.out.println("Tracking rider location...");
                try {
                    Thread.sleep(250);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            System.out.println("Tracking stopped.");
        }

        void stopTracking() {       // safe stop (Thread.stop() is deprecated)
            running = false;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        BillThread bill = new BillThread();
        TrackingThread tracking = new TrackingThread();
        System.out.println("State before start: " + bill.getState());

        bill.start();               // start: runs run() on a new thread
        tracking.start();
        System.out.println("State after start: " + bill.getState());

        bill.join();                // join: receipt needs the finished bill
        System.out.println("Receipt printed: Rs. " + bill.total);

        tracking.stopTracking();    // stop the tracking loop
        tracking.join();
        System.out.println("State at end: " + bill.getState());
    }
}
