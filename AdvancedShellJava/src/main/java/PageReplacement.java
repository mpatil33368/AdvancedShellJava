public interface PageReplacement {
    void load(int page);
    void access(int page);
    int evict();
    String getName();
}
