import java.util.*;

public class MemoryManager {
    private int frames;
    private PageReplacement replacer;
    private Map<Integer, Integer> pageTable = new HashMap<>(); // page -> frame
    private int pageFaults = 0;
    private int nextFrame = 0;

    public MemoryManager(int frames) {
        this.frames = frames;
        this.replacer = new FIFOReplacement(frames);
    }

    public void setReplacementPolicy(PageReplacement r) { this.replacer = r; }

    public void accessPage(int page) {
        if (pageTable.containsKey(page)) {
            replacer.access(page);
            return;
        }
        pageFaults++;
        if (pageTable.size() < frames) {
            pageTable.put(page, nextFrame++);
            replacer.load(page);
        } else {
            int toRemove = replacer.evict();
            pageTable.remove(toRemove);
            // assign the freed frame
            pageTable.put(page, 0); // we don't track frame numbers robustly — demo level
            replacer.load(page);
        }
    }

    public void demo(int totalPages, boolean useLRU) {
        if (useLRU) setReplacementPolicy(new LRUReplacement(frames));
        else setReplacementPolicy(new FIFOReplacement(frames));
        Random r = new Random();
        System.out.printf("Memory demo: frames=%d pages=%d policy=%s%n", frames, totalPages, replacer.getName());
        for (int i=0;i<totalPages;i++) {
            int p = r.nextInt(10); // pages 0..9
            System.out.println("Access page "+p);
            accessPage(p);
        }
        System.out.println("Page faults: " + pageFaults);
    }
}
