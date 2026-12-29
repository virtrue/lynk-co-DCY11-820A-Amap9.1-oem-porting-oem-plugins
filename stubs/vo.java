import android.app.Activity;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.location.Location;
import com.autonavi.amapauto.jni.protocol.data.PowerInfoData;
import com.autonavi.amapauto.location.model.LocDrPos;
import com.autonavi.amapauto.location.model.LocMMFeedbackInfo;
import com.autonavi.amapauto.location.model.LocMountAngle;

/* compile-only stub of 9.1 defpackage.vo (default channel).
   Concrete no-op bodies mirror the real defaults so the stub chain compiles;
   at runtime the real vo in classes.dex provides the implementations. */
public class vo implements cp {
    @Override
    public boolean startup() { return true; }

    @Override
    public boolean cleanup() { return true; }

    @Override
    public int getIntValue(int i) { return 0; }

    @Override
    public boolean getBooleanValue(int i) { return false; }

    @Override
    public String getStringValue(int i) { return null; }

    @Override
    public float getFloatValue(int i) { return 0.0f; }

    @Override
    public void onActivityLifecycleChanged(Activity activity, int i) { }

    @Override
    public void notifyAmapAutoState(int i) { }

    /* ---- members below are NOT on cp itself but on its sub-interfaces; they are
       declared here so the port's @Override chain compiles against the stub tree.
       Signatures verified against real vo.java in src91. ---- */
    public LocDrPos getLocationInfo(Location location) { return null; }

    public String getMapMatchFeedbackInfo(LocMMFeedbackInfo info) { return null; }

    public LocMountAngle getMountAngleInfo() { return null; }

    public void notifyISLElecInfo(double d, double d2, int i, int i2) { }

    public void notifyISLRoadInfo(String str, int i) { }

    public void notifyISLJctWayInfo(double d, double d2, int i) { }

    public int requestFocus(int i, int i2, int i3, AudioManager.OnAudioFocusChangeListener listener) { return 0; }

    public void abandomFocus(int i) { }

    public AudioAttributes getCustomAudioAttribute(int i, AudioAttributes attributes) { return attributes; }

    public int getSystemVolume() { return 0; }

    public void setSystemVolume(int i, int i2) { }

    public int getSystemMaxVolume() { return 0; }

    public PowerInfoData getPowertrainLoss() { return null; }
}
