import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class LockedCounter {
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition changed = lock.newCondition();
    private final PrintWriter log;
    private int ready = 0;                  // shared resource

    LockedCounter(PrintWriter log) { this.log = log; }

    // writes each thread action to the log file
    void record(String action) {
        log.println(Thread.currentThread().getName() + " - " + action);
    }

    void place() throws InterruptedException {
        lock.lock();
        try {
            while (ready == 1) {
                record("wait");
                changed.await();            // replaces wait()
            }
            ready = 1;
            record("placed order, notify");
            changed.signalAll();            // replaces notifyAll()
        } finally {
            lock.unlock();                  // always release the lock
        }
    }

    void pickUp() throws InterruptedException {
        lock.lock();
        try {
            while (ready == 0) {
                record("wait");
                changed.await();
            }
            ready = 0;
            record("picked up order, notify");
            changed.signalAll();
        } finally {
            lock.unlock();
        }
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        try (PrintWriter log = new PrintWriter(new FileWriter("thread_log.txt"), true)) {
            LockedCounter counter = new LockedCounter(log);

            Thread chef = new Thread(() -> {
                counter.record("start");
                try {
                    for (int i = 0; i < 3; i++) counter.place();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                counter.record("stop");
            }, "Chef");

            Thread rider = new Thread(() -> {
                counter.record("start");
                try {
                    for (int i = 0; i < 3; i++) counter.pickUp();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                counter.record("stop");
            }, "Rider");

            chef.start();
            rider.start();
            chef.join();
            rider.join();
        }
        System.out.println("Done. Thread actions saved in thread_log.txt");
    }
}
