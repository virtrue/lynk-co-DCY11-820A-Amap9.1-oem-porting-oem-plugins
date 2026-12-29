import android.location.Location;
import android.os.SystemClock;
import android.util.Log;

/** Speed text on DCY11. No registration, location writes or permission changes. */
final class DcySpeed {
    private static final String TAG = "DCYSpeed1";
    static final int TTL_MS = 2500;
    private static long newest;
    private static long retryAt;
    private static int last = -3;
    private static boolean warned;

    // Prefer the library loaded by the app. Some loaders use dlopen without
    // registering the same module with ART. Allow the normal startup to finish first.
    private static native int publish(int seconds, int millisAndValue);

    private static int send(long now, int seconds, int data) {
        try {
            return publish(seconds, data);
        } catch (UnsatisfiedLinkError e) {
            if (retryAt == 0) retryAt = now + 5000;
            if (now < retryAt) throw e;
            retryAt = now + 60000;
            System.loadLibrary("autonavi");
            return publish(seconds, data);
        }
    }

    // Codes: 0 = no DCY11 input yet, 1 = unavailable, 2..302 = 0..300 km/h.
    static int code(Location fix, long now, long sample) {
        if (sample <= 0 || sample > now || now - sample >= TTL_MS
                || !fix.hasSpeed() || fix.isFromMockProvider()) return 1;
        float kmh = (float) (fix.getSpeed() * 3.6d);
        return kmh >= 0 && kmh <= 300 ? 2 + (int) kmh : 1;
    }

    static synchronized void accept(Location fix) {
        try {
            if (!AccPower.direct() || fix == null || !"gps".equals(fix.getProvider())) return;
            long sample = fix.getElapsedRealtimeNanos() / 1000000L;
            long now = SystemClock.elapsedRealtime();
            // Repeated or reordered fixes cannot extend the age of a previous sample.
            if (sample > 0 && sample <= newest) return;
            int value = code(fix, now, sample);
            long time = sample > 0 && sample <= now ? sample : now;
            int previous = send(now, (int) (time / 1000), ((int) (time % 1000) << 10) | value);
            if (previous < 0) {
                if (!warned) Log.w(TAG, "clock unavailable; original display");
                warned = true;
                return;
            }
            if (sample > 0 && sample <= now) newest = sample;
            if (value != last || warned) {
                Log.i(TAG, "fixEt=" + sample + " age=" + (now - sample) + " kph=" + (value - 2)
                        + " prevText=" + ((previous & 1023) - 2) + " count=" + (previous >>> 10));
            }
            last = value;
            warned = false;
        } catch (RuntimeException | LinkageError e) {
            if (!warned) Log.w(TAG, "display unavailable: " + e.getClass().getSimpleName());
            warned = true;
        }
    }
}
