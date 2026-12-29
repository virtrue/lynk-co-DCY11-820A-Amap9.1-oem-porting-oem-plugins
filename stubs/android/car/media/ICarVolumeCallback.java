package android.car.media;

import android.os.Binder;
import android.os.IBinder;

public interface ICarVolumeCallback {
    IBinder asBinder();

    void onGroupVolumeChanged(int groupId, int flags);

    void onMasterMuteChanged(int flags);

    abstract class Stub extends Binder implements ICarVolumeCallback {
        public IBinder asBinder() {
            return this;
        }
    }
}
