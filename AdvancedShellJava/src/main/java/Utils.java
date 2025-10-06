public class Utils {
    public static void sleepMs(long ms) {
        try { Thread.sleep(ms); } catch(InterruptedException e){}
    }
}
