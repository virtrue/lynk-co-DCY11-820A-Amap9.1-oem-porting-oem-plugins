import android.content.Context;
import android.os.Build;
import android.util.Log;
import com.autonavi.amapauto.offline.model.StorageInfo;
import java.io.File;
import java.io.IOException;

/**
 * Parked map5 experiment on DCY11.
 *
 * Only 40004 is redirected, and only to a dedicated directory under this app's
 * own external files directory. 40005 is left untouched. Creating the test
 * directory is the only write; no existing map data or OEM volume is moved or
 * deleted. Any failure falls back to the original implementation.
 */
public final class Map5Route {
    static final String TAG = "DCYMap5";
    static final String CHILD = "map5-volume";
    static volatile String testPath;
    private static int inner, innerFallback, other, lists;

    static boolean eligible(String device) {
        return "dcy11".equals(device);
    }

    static File testRoot(File base) throws IOException {
        if (base == null) return null;
        File canonical = base.getCanonicalFile();
        if (!canonical.isDirectory()) return null;
        File root = new File(canonical, CHILD);
        if (!canonical.equals(root.getCanonicalFile().getParentFile())) return null;
        if (!root.isDirectory() && !root.mkdirs() && !root.isDirectory()) return null;
        if (!root.isDirectory() || !root.canRead() || !root.canWrite()) return null;
        return root;
    }

    private static File lookup(Context context) {
        if (context == null || !eligible(Build.DEVICE)) return null;
        try {
            File base = context.getExternalFilesDir(null);
            if (base == null) {
                Log.i(TAG, "ROOT key=40004 route=baseline reason=no_external_files");
                return null;
            }
            File root = testRoot(base);
            if (root == null) {
                Log.i(TAG, "ROOT key=40004 route=baseline base=" + base.getAbsolutePath());
                return null;
            }
            testPath = root.getAbsolutePath();
            Log.i(TAG, "ROOT key=40004 base=" + base.getAbsolutePath() + " test=" + testPath);
            return root;
        } catch (Throwable t) {
            Log.w(TAG, "ROOT key=40004 route=baseline error=" + t.getClass().getSimpleName());
            return null;
        }
    }

    /** Channel override path. Returns null to delegate to the original channel. */
    public static String candidate(Context context) {
        File root = lookup(context);
        synchronized (Map5Route.class) {
            if (root != null) {
                ++inner;
                Log.i(TAG, "CAND key=40004 route=test");
                return root.getAbsolutePath();
            }
            ++innerFallback;
            Log.i(TAG, "CAND key=40004 route=baseline");
            return null;
        }
    }

    /** Primary-DEX calls: nu.g(40004), nu.c(40005), and nu.getDiskInfoList metadata. */
    public static String path(uo manager, int key) {
        if (key == 40004) {
            Context context = null;
            try {
                context = ee.B().f();
            } catch (Throwable t) {
                Log.w(TAG, "PATH key=40004 context_unavailable");
            }
            File root = lookup(context);
            synchronized (Map5Route.class) {
                if (root != null) {
                    ++inner;
                    Log.i(TAG, "PATH key=40004 route=test");
                    return root.getAbsolutePath();
                }
                ++innerFallback;
                Log.i(TAG, "PATH key=40004 route=baseline");
            }
        } else {
            synchronized (Map5Route.class) {
                ++other;
                Log.i(TAG, "PATH key=" + key + " route=unchanged");
            }
        }
        return manager.getStringValue(key);
    }

    /** Observe enumeration only; preserve ordering, entries, errors and caller identity. */
    public static StorageInfo[] disks(int type) {
        synchronized (Map5Route.class) { ++lists; }
        Log.i(TAG, "LIST request type=" + type);
        StorageInfo[] result = nu.a(type);
        int hits = 0;
        String expected = testPath;
        if (result != null && expected != null) {
            for (StorageInfo item : result) {
                if (item != null && expected.equals(item.path)) ++hits;
            }
        }
        Log.i(TAG, "LIST type=" + type + " count=" + (result == null ? 0 : result.length) + " test=" + hits);
        return result;
    }

    public static synchronized String summary() {
        return "inner=" + inner + " fallback=" + innerFallback + " other=" + other + " lists=" + lists
                + " test=" + (testPath == null ? "unset" : "ready");
    }
}
