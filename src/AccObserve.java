import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;
import com.ecarx.xui.adaptapi.FunctionStatus;
import com.ecarx.xui.adaptapi.car.Car;
import com.ecarx.xui.adaptapi.car.ICar;
import com.ecarx.xui.adaptapi.car.sensor.ISensor;

/** P06: observe ignition changes, then queue paired notifications through AccPower. */
final class AccObserve {
    private static final String TAG = "DCYAcc1";
    private static final int IGNITION = ISensor.SENSOR_TYPE_IGNITION_STATE;
    private static final int UNDEFINED = 2097409;
    private static int generation;
    private static int pendingDetach;
    private static HandlerThread thread;
    private static Handler queue;
    private static volatile Session current;

    static synchronized void start(Object owner, Context app) {
        if (app == null || !"dcy11".equalsIgnoreCase(Build.DEVICE)) return;
        if (current != null && current.owner == owner) return;
        if (current != null) stop(current.owner);
        if (app.checkSelfPermission("android.car.permission.CAR_VENDOR_EXTENSION")
                != PackageManager.PERMISSION_GRANTED) {
            Log.w(TAG, "SKIP permission denied");
            return;
        }
        Session s = new Session(owner, app, ++generation);
        if (thread == null) {
            thread = new HandlerThread(TAG);
            thread.start();
            queue = new Handler(thread.getLooper());
        }
        current = s;
        queue.post(s);
    }

    static synchronized void stop(Object owner) {
        final Session s = current;
        if (s == null || s.owner != owner) return;
        current = null;
        queue.removeCallbacks(s);
        ++pendingDetach;
        // A replacement session runs on this same queue, after the old detach.
        queue.post(new Runnable() {
            @Override public void run() {
                s.detach();
                synchronized (AccObserve.class) {
                    if (--pendingDetach == 0 && current == null) {
                        thread.quitSafely();
                        thread = null;
                        queue = null;
                    }
                }
            }
        });
    }

    private static synchronized void retry(Session s) {
        if (current == s) queue.postDelayed(s, 500);
    }

    private static synchronized void failed(Session s) {
        if (current == s) stop(s.owner);
    }

    private static final class Session implements Runnable, ISensor.ISensorListener {
        final Object owner;
        final Context app;
        final int id;
        final long began = SystemClock.elapsedRealtime();
        ISensor sensor;
        int tries;
        boolean attempted;
        private int last = UNDEFINED;
        private int events;
        private boolean registered;
        private final AccPower power = new AccPower();
        private final Handler main = new Handler(android.os.Looper.getMainLooper());

        Session(Object owner, Context app, int id) {
            this.owner = owner;
            this.app = app;
            this.id = id;
        }

        private void log(String text) {
            Log.i(TAG, "gen=" + id + " et=" + SystemClock.elapsedRealtime()
                    + " tid=" + Process.myTid() + " " + text);
        }

        @Override public void run() {
            if (current != this) return;
            String stage = "create";
            try {
                if (tries == 0) {
                    log("BEGIN pid=" + Process.myPid() + " uid=" + Process.myUid());
                    ICar car = Car.create(app);
                    if (car == null) { log("NULL_CAR"); failed(this); return; }
                    stage = "sensor";
                    sensor = car.getSensorManager();
                    if (sensor == null) { log("NO_SENSOR"); failed(this); return; }
                }
                stage = "query";
                ++tries;
                FunctionStatus support = sensor.isSensorSupported(IGNITION);
                int value = sensor.getSensorEvent(IGNITION);
                if (current != this) return;
                log("QUERY n=" + tries + " support=" + support + " value=" + value);
                if (value == UNDEFINED || support != FunctionStatus.active) {
                    if (tries < 41 && SystemClock.elapsedRealtime() - began < 20000) {
                        retry(this);
                    } else {
                        log("TIMEOUT");
                        failed(this);
                    }
                    return;
                }
                // Store the snapshot before register; a callback may run inside it.
                synchronized (this) { last = value; power.accept(value, false); }
                stage = "register";
                attempted = true;
                boolean ok = sensor.registerListener(this, IGNITION);
                synchronized (this) {
                    registered = ok;
                    log("REGISTER result=" + ok + " earlyEvents=" + events);
                }
                if (!ok) failed(this);
            } catch (RuntimeException | LinkageError e) {
                log("FAIL stage=" + stage + " error=" + e.getClass().getSimpleName());
                failed(this);
            }
        }

        @Override public synchronized void onSensorEventChanged(int type, int value) {
            if (type != IGNITION || current != this) return;
            int previous = last;
            String kind;
            if (value == UNDEFINED) kind = "undefined";
            else if (!registered || previous == UNDEFINED) kind = "snapshot";
            else if (previous == value) kind = "duplicate";
            else kind = "change";
            last = value;
            log("EVENT n=" + (++events) + " phase=" + (registered ? "live" : "registering")
                    + " kind=" + kind + " prev=" + previous + " value=" + value);
            final Boolean edge = power.accept(value, registered);
            if (edge == null) return;
            final int event = events;
            boolean queued = main.post(new Runnable() {
                @Override public void run() {
                    if (current != Session.this) {
                        log("DROP stale n=" + event);
                        return;
                    }
                    power.deliver(id, event, edge.booleanValue());
                }
            });
            if (!queued) log("DROP main stopped n=" + event);
        }

        @Override public synchronized void onSensorSupportChanged(int type, FunctionStatus status) {
            if (type != IGNITION || current != this) return;
            power.support(status == FunctionStatus.active);
            if (status != FunctionStatus.active) last = UNDEFINED;
            log("SUPPORT status=" + status);
        }

        @Override public void onSensorValueChanged(int type, float value) {
            if (type == IGNITION && current == this) log("FLOAT ignored=" + value);
        }

        void detach() {
            if (!attempted) { log("END no registration"); return; }
            try {
                sensor.unregisterListener(this);
                log("UNREGISTER returned");
            } catch (RuntimeException | LinkageError e) {
                log("FAIL stage=unregister error=" + e.getClass().getSimpleName());
            }
        }
    }
}
