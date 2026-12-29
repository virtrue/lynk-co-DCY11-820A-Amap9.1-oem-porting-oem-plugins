package android.car;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;

/* android.car compile-only stubs (framework car APIs are not in the public SDK).
   At runtime the head unit's boot classpath provides the real classes; on a
   phone they are absent, which the port guards against. */

public class Car {
    public static final String AUDIO_SERVICE = "audio";

    public static Car createCar(Context context, ServiceConnection serviceConnection) {
        throw new RuntimeException("stub");
    }

    public boolean isConnected() { throw new RuntimeException("stub"); }

    public void connect() { }

    public void disconnect() { }

    public Object getCarManager(String serviceName) { throw new RuntimeException("stub"); }
}
