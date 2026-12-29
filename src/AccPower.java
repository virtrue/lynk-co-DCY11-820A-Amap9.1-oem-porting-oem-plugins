import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import com.autonavi.amapauto.jni.protocol.AndroidProtocolExe;

/** One instance per sensor subscription. Only recognized ignition states are actionable. */
final class AccPower {
    private static final int OFF = 2097411, START = 2097414, DRIVING = 2097415;
    private static final String TAG = "DCYAcc2";
    private boolean awake;
    private boolean pendingOn;
    private boolean supported = true;

    static boolean direct() {
        return "dcy11".equalsIgnoreCase(Build.DEVICE);
    }

    void support(boolean active) {
        supported = active;
        if (!active) awake = false;
    }

    // All state transitions run under the sensor session's lock. The caller
    // queues delivery in this order and rechecks the generation on the main thread.
    Boolean accept(int value, boolean live) {
        if (!supported) return null;
        if (value == START || value == DRIVING) {
            awake = true;
            if (live && pendingOn) {
                pendingOn = false;
                return Boolean.TRUE;
            }
        } else if (value == OFF) {
            boolean notify = live && awake && !pendingOn;
            awake = false;
            if (notify) {
                pendingOn = true;
                return Boolean.FALSE;
            }
        } else if (value == 2097409) {
            // No OFF inference across a gap. Keep a previously observed OFF
            // paired with the next explicit START/DRIVING in this subscription.
            awake = false;
        }
        return null;
    }

    void deliver(int generation, int event, boolean on) {
        String key = "gen=" + generation + " n=" + event + " on=" + on;
        Log.i(TAG, "CALL " + key + " et=" + SystemClock.elapsedRealtime());
        try {
            AndroidProtocolExe.nativeAccOn(0, on);
            Log.i(TAG, "RETURN " + key + " et=" + SystemClock.elapsedRealtime());
        } catch (RuntimeException | LinkageError error) {
            Log.w(TAG, "FAIL " + key + " error=" + error.getClass().getSimpleName());
        }
    }
}
