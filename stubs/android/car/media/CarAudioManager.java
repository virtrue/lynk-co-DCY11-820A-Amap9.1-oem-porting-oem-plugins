package android.car.media;

import android.os.IBinder;

public class CarAudioManager {
    public int getVolumeGroupIdForUsage(int usage) { throw new RuntimeException("stub"); }

    public int getGroupVolume(int groupId) { throw new RuntimeException("stub"); }

    public int getGroupMaxVolume(int groupId) { throw new RuntimeException("stub"); }

    public void setGroupVolume(int groupId, int value, int flags) { }

    public void registerVolumeCallback(IBinder binder) { }

    public void unregisterVolumeCallback(IBinder binder) { }
}
