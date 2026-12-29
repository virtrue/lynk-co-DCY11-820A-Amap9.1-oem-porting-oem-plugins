import android.location.Location;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;

public class CheckSpeed {
    private static int count;
    private static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        System.out.println("PASS " + msg);
        count++;
    }
    public static void main(String[] args) {
        long now = SystemClock.now;
        Location l = new Location();
        l.sample = now - 11;
        check(DcySpeed.code(l, now, l.sample) == 2, "valid standstill");
        l.speed = 3.55f;
        check(DcySpeed.code(l, now, l.sample) == 14, "truncate 12.78 km/h to 12");
        check(DcySpeed.code(l, now, now - 2499) == 14, "last valid millisecond");
        check(DcySpeed.code(l, now, now - 2500) == 1, "expired at 2500");
        check(DcySpeed.code(l, now, now + 1) == 1, "future");
        check(DcySpeed.code(l, now, 0) == 1, "missing timestamp");
        l.has = false;
        check(DcySpeed.code(l, now, l.sample) == 1, "missing speed");
        l.has = true;
        l.mock = true;
        check(DcySpeed.code(l, now, l.sample) == 1, "mock");
        l.mock = false;
        for (float bad : new float[]{-0.01f, Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, 84f}) {
            l.speed = bad;
            check(DcySpeed.code(l, now, l.sample) == 1, "bad input " + bad);
        }
        l.speed = 4.75f;
        DcySpeed.accept(null);
        l.provider = "network";
        DcySpeed.accept(l);
        l.provider = "gps";
        Build.DEVICE = "other";
        DcySpeed.accept(l);
        check(Log.lines.isEmpty(), "null/network/other model never publish");
        Build.DEVICE = "dcy11";
        DcySpeed.accept(l);
        DcySpeed.accept(l);
        check(Log.lines.size() == 1 && Log.lines.get(0).contains("UnsatisfiedLinkError"),
                "absent native bridge fails locally and warns once");
        check(l.speed == 4.75f && l.sample == now - 11, "sample untouched");
        System.out.println("TOTAL " + count);
    }
}
