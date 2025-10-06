import java.util.*;
import java.util.concurrent.*;

public class ProducerConsumerDemo implements Runnable {
    private SyncManager sync;
    private final Queue<Integer> buffer = new LinkedList<>();
    private final int CAP = 5;

    public ProducerConsumerDemo(SyncManager sync) { this.sync = sync; }

    @Override
    public void run() {
        ExecutorService ex = Executors.newFixedThreadPool(2);
        ex.submit(this::producer);
        ex.submit(this::consumer);
    }

    private void producer() {
        int i=0;
        while (i<20) {
            try {
                sync.semaphore.acquire();
                if (buffer.size() < CAP) {
                    buffer.offer(i++);
                    System.out.println("Produced " + (i-1));
                }
                sync.semaphore.release();
                Thread.sleep(200);
            } catch(Exception e){}
        }
    }
    private void consumer() {
        int c=0;
        while (c<20) {
            try {
                sync.semaphore.acquire();
                Integer val = buffer.poll();
                if (val!=null) {
                    System.out.println("Consumed "+val);
                    c++;
                }
                sync.semaphore.release();
                Thread.sleep(350);
            } catch(Exception e){}
        }
    }
}
