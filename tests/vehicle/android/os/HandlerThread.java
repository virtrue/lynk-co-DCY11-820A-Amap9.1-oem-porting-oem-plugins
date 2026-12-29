package android.os;
public class HandlerThread {
    public static int open;
    public HandlerThread(String name) {}
    public void start() { if (++open != 1) throw new AssertionError("duplicate thread"); }
    public Looper getLooper() { return null; }
    public boolean quitSafely() { if (--open != 0) throw new AssertionError("double quit"); return true; }
}
