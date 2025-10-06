import java.util.*;

public class LRUReplacement implements PageReplacement {
    private LinkedHashMap<Integer, Integer> map;
    private int capacity;
    public LRUReplacement(int cap) {
        capacity = cap;
        map = new LinkedHashMap<>(cap, 0.75f, true);
    }
    public void load(int page) {
        if (map.size() >= capacity) {
            Integer first = map.keySet().iterator().next();
            map.remove(first);
        }
        map.put(page, 1);
    }
    public void access(int page) { if (map.containsKey(page)) map.get(page); }
    public int evict() { if (map.isEmpty()) return -1; return map.keySet().iterator().next(); }
    public String getName() { return "LRU"; }
}
