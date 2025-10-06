import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;

public class SyncManager {
    public final ReentrantLock mutex = new ReentrantLock();
    public final Semaphore semaphore = new Semaphore(1);
}
