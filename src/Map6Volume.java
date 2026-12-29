import android.content.Context;
import android.os.Build;
import android.util.Log;
import com.ecarx.xui.adaptapi.policy.IStoragePolicy;
import com.ecarx.xui.adaptapi.policy.Policy;

/** Compare the documented volume with our candidate without opening any OEM files. */
final class Map6Volume implements Runnable {
    private static final String TAG = "DCYMap6";
    private static boolean started;
    private final Context context;

    private Map6Volume(Context app) {
        context = app;
    }

    static synchronized void start(Context app) {
        if (started || app == null || !"dcy11".equals(Build.DEVICE)) return;
        started = true;
        new Thread(new Map6Volume(app), "Map6Volume").start();
    }

    @Override public void run() {
        String stage = "create";
        try {
            Policy policy = Policy.create(context);
            if (policy == null) { Log.w(TAG, "no_policy"); return; }
            stage = "storage";
            IStoragePolicy storage = policy.getStoragePolicy();
            if (storage == null) { Log.w(TAG, "no_storage"); return; }
            stage = "volume";
            String path = storage.getVolumeFullPath(IStoragePolicy.VOLUME_PRIVATE_MAP);
            if (path == null || path.trim().isEmpty()) { Log.w(TAG, "empty_volume"); return; }
            String volume = path.trim();
            while (volume.length() > 1 && volume.endsWith("/")) {
                volume = volume.substring(0, volume.length() - 1);
            }
            String candidate = Map5Route.testPath;
            Log.i(TAG, "volume=4 oemMatch=" + "/mnt/product/navi".equals(volume)
                    + " candidate=" + (candidate == null ? "unknown" :
                    (volume.equals(candidate) ? "same" : "different")));
        } catch (RuntimeException | LinkageError ex) {
            Log.w(TAG, stage + " failed: " + ex.getClass().getSimpleName());
        }
    }
}
