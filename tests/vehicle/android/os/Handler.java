package android.os;
import java.util.ArrayDeque;
public class Handler {
    public static final ArrayDeque<Runnable> jobs = new ArrayDeque<>();
    public Handler(Looper looper) {}
    public boolean post(Runnable r) { return jobs.add(r); }
    public boolean postDelayed(Runnable r, long delay) {
        if (delay != 500) throw new AssertionError("delay");
        SystemClock.now += delay;
        return post(r);
    }
    public void removeCallbacks(Runnable r) { jobs.removeIf(job -> job == r); }
    public static void drain() {
        int n = 0;
        while (!jobs.isEmpty()) {
            if (++n > 50) throw new AssertionError("unbounded retry");
            jobs.remove().run();
        }
    }
}
