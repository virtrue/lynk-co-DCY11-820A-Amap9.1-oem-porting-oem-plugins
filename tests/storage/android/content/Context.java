package android.content;

import java.io.File;

public class Context {
    public static File external;

    public File getExternalFilesDir(String type) {
        return external;
    }
}
