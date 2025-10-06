import java.util.LinkedList;
import java.util.Queue;

public class FIFOReplacement implements PageReplacement {
    private Queue<Integer> q;
    private int capacity;
    public FIFOReplacement(int cap){ capacity=cap; q=new LinkedList<>(); }
    public void load(int page) { if (q.size()==capacity) q.poll(); q.offer(page); }
    public void access(int page) {}
    public int evict() { return q.isEmpty()? -1 : q.poll(); }
    public String getName() { return "FIFO"; }
}
