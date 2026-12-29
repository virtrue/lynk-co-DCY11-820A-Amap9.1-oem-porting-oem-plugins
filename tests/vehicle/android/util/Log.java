package android.util;
import java.util.ArrayList;
public class Log {
    public static final ArrayList<String> lines = new ArrayList<>();
    public static int i(String tag, String msg) { lines.add(msg); return 0; }
    public static int w(String tag, String msg) { return i(tag, msg); }
}
