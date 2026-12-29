import android.car.Car;
import android.car.media.CarAudioManager;
import android.car.media.ICarVolumeCallback;
import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import com.autonavi.amapauto.jni.protocol.AndroidProtocolExe;
import com.ecarx.sdk.device.IEcarxIdWatcher;
import com.ecarx.sdk.openapi.ECarXApiClient;
import com.ecarx.sdk.vehicle.VehicleAPI;
import com.ecarx.sdk.vehicle.carinfo.ICarInfo;
import com.ecarx.sdk.vehicle.dashboard.IDashboard;

/**
 * DCY11 通道链 9.1 移植 · AndroidO 层（四层第 2 层）。
 * 源自 4.3 JILI_AndroidO_InteractionImpl，适配点：
 *  - Car.createCar 字段初始化（审查 F9 裸露点）改为 ensureCar() 惰性创建 + 全套 try/catch，
    手机上无 android.car 时静默退化为 super 的通用音频路径
 *  - requestFocus/abandomFocus 适配 9.1 四参/带参签名：
    requestFocus(streamType, durationHint, audioType, listener) —— 车机路径仍按 4.3
    用 usage=12/contentType=20 的 AudioFocusRequest，listener 采用调用方传入的
    （为空时用内部空监听），失败回退 super
 *  - CarNotConnectedException 的显式 catch 改为 catch Exception（等价，少一个 stub 依赖）
 *  - 能源类型取 6.1 版（API>=26 走 ICarInfo 1049088）
 *  - uuid 落盘改用 Gkui 基类的 app 私有目录实现
 */
public class JILI_AndroidO_InteractionImpl extends JILI_Gkui_Default_InteractionImpl {
    private static final String TAG = "JILI_AndroidO_91";

    private CarAudioManager mCarAudioManager;
    private VehicleAPI vehicleAPI = null;
    private IDashboard dashboard = null;
    private Object mEcarxIdWatcher = null;
    private IDashboard.IDashboardHintObserver dashboardHintObserver = null;
    private AudioFocusRequest mFocusRequest = null;
    private AudioManager mAudioManager = null;
    private AudioAttributes mPlaybackAttributes = null;
    private Handler mFocusHandler = null;
    /* 12s：车测正常持焦仅 ~2s/句，看门狗每次请求都重置计时，只在"最后一句被掐断"
       的泄漏路径才会真正超时；超时后音乐事件性压低无法自愈，越短越好。
       长单句播报极少超 10s，12s 几乎不会切断在播语音。 */
    private static final long FOCUS_WATCHDOG_MS = 12000L;
    private String uuid = null;
    private int mVolumeGroupId = 0;
    private Car mCar = null; /* F9：惰性创建，见 ensureCar() */
    private final AudioManager.OnAudioFocusChangeListener oafcListener =
            new AudioManager.OnAudioFocusChangeListener() {
                @Override
                public void onAudioFocusChange(int i) {
                    Log.d(TAG, "onAudioFocusChange=" + i);
                }
            };

    protected final ServiceConnection mServiceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            try {
                Log.d(TAG, "carservice onServiceConnected");
                if (mCar == null) {
                    return;
                }
                mCarAudioManager = (CarAudioManager) mCar.getCarManager(Car.AUDIO_SERVICE);
                int volumeGroupIdForUsage = mCarAudioManager.getVolumeGroupIdForUsage(12);
                mVolumeGroupId = volumeGroupIdForUsage;
                Log.d(TAG, "carservice groupId=" + volumeGroupIdForUsage
                        + " volume=" + mCarAudioManager.getGroupVolume(volumeGroupIdForUsage));
                mCarAudioManager.registerVolumeCallback(mVolumeChangeCallback.asBinder());
            } catch (Throwable t) {
                Log.w(TAG, "Failed to correctly connect to car", t);
            }
        }

        @Override
        public void onServiceDisconnected(ComponentName componentName) {
            Log.d(TAG, "carservice onServiceDisconnected");
            mCarAudioManager = null;
        }
    };

    private final ICarVolumeCallback mVolumeChangeCallback = new ICarVolumeCallback.Stub() {
        @Override
        public void onGroupVolumeChanged(int i, int i2) {
            try {
                if (i != mVolumeGroupId) {
                    Log.d(TAG, "onGroupVolumeChanged groupId no navi=" + i);
                    return;
                }
                int groupVolume = mCarAudioManager.getGroupVolume(i);
                Log.d(TAG, "onGroupVolumeChanged groupId=" + i + " volume=" + groupVolume);
                notifySystemVolumeChanged(groupVolume);
            } catch (Throwable t) {
                Log.w(TAG, "onGroupVolumeChanged failed", t);
            }
        }

        @Override
        public void onMasterMuteChanged(int i) {
        }
    };

    public JILI_AndroidO_InteractionImpl(Context context) {
        super(context);
    }

    /* 4.3 里音量变化经 gk.a().a(volume) 通知引擎；9.1 里引擎侧走音量广播，
     这里仅记录日志，不再外呼（避免与 9.1 原生音量链双写）。 */
    protected void notifySystemVolumeChanged(int volume) {
        Log.d(TAG, "navi group volume now=" + volume);
    }

    private void ensureCar() {
        if (this.mCar != null) {
            return;
        }
        try {
            this.mCar = Car.createCar(this.mContext, this.mServiceConnection);
            Log.d(TAG, "Car.createCar ok=" + (this.mCar != null));
        } catch (Throwable t) {
            Log.w(TAG, "Car.createCar failed (non-car device?)", t);
            this.mCar = null;
        }
    }

    @Override
    public boolean startup() {
        try {
            ensureCar();
            startConnectCarVolume();
        } catch (Throwable t) {
            Log.w(TAG, "startup car volume failed", t);
        }
        return super.startup();
    }

    @Override
    public boolean cleanup() {
        try {
            cleanupAudioManager();
        } catch (Throwable t) {
            Log.w(TAG, "cleanupAudioManager failed", t);
        }
        try {
            if (this.mDeviceAPI != null) {
                this.mDeviceAPI.dettachEcarxIdWatcher();
            }
        } catch (Throwable t) {
            Log.w(TAG, "dettachEcarxIdWatcher failed", t);
        }
        try {
            unregisterAccStratusChange();
        } catch (Throwable t) {
            Log.w(TAG, "unregisterAccStratusChange failed", t);
        }
        return super.cleanup();
    }

    @Override
    public int requestFocus(int streamType, int durationHint, int audioType,
                            AudioManager.OnAudioFocusChangeListener listener) {
        /* 9.1 基座混音共存语义：app 内部的 durationHint=1 不是 AUDIOFOCUS_GAIN。
           与 rf.requestFocusDefalutImpl 一致，未显式要求焦点时直接报成功，
           避免车机路径把共存误作永久独占而压低音乐。 */
        if (durationHint == 1 && !bq.i().a(bq.Z, false)) {
            /* C5 (0.9.65, 2026-11-29 车测定案)：共存模式必须真请求系统焦点。
               车测证据：平台靠 AudioFocusImplDCY11 在焦点请求时发
               AudioControlMode=01120001 开门帧（VNS→CAN→功放），打开
               BUS01_NAV_GUIDANCE(bus1)；0.9.62 跳焦点则不发帧、bus1 不开、
               播报无声。且"音乐正在播放"并不能带开 bus1——音乐在 bus0，
               两条总线独立门控（实测：音乐持 GAIN 焦点时导航连播 6 次全部
               无声）。因此 C4 的"有音乐就跳焦点"分支作废。
               但也不能用原 hint：内部语义 1 在 Android 是 AUDIOFOCUS_GAIN
               永久独占，0.9.4 时代正是它让音乐收到永久失焦而被压低/暂停
               （构建记录 §16 老故障）。改为
               AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK(3) 瞬时焦点：车测（压低
               模式+音乐在播）证明导航开门有声、音乐只短暂轻压即自动恢复，
               平台对 usage=12 请求有 exceptfail 例外放行，不会被音乐 GAIN
               锁死。引擎每句播报后仍会调 abandomFocus，释放链路不变。 */
            Log.d(TAG, "requestFocus mix together -> transient may-duck focus");
            durationHint = 3; // AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
            try {
                if (this.mAudioManager != null && this.mFocusRequest != null) {
                    this.mAudioManager.abandonAudioFocusRequest(this.mFocusRequest);
                    this.mFocusRequest = null;
                }
                cancelFocusWatchdog();
            } catch (Throwable t) {
                Log.w(TAG, "stale focus release failed", t);
            }
        }
        try {
            if (Build.VERSION.SDK_INT >= 26 && this.mContext != null) {
                this.mAudioManager =
                        (AudioManager) this.mContext.getSystemService(Context.AUDIO_SERVICE);
                this.mPlaybackAttributes = new AudioAttributes.Builder()
                        .setUsage(12).setContentType(20).build();
                this.mFocusRequest = new AudioFocusRequest.Builder(durationHint)
                        .setAudioAttributes(this.mPlaybackAttributes)
                        .setAcceptsDelayedFocusGain(true)
                        .setWillPauseWhenDucked(true)
                        .setOnAudioFocusChangeListener(listener != null ? listener : this.oafcListener)
                        .build();
                Log.d(TAG, "requestAudioFocus usage=12 contentType=20 hint=" + durationHint);
                final AudioFocusRequest req = this.mFocusRequest;
                int result = this.mAudioManager.requestAudioFocus(req);
                if (result != 0) { // AUDIOFOCUS_REQUEST_FAILED == 0
                    scheduleFocusWatchdog(req);
                }
                return result;
            }
        } catch (Throwable t) {
            Log.w(TAG, "requestFocus car path failed, fallback", t);
        }
        return super.requestFocus(streamType, durationHint, audioType, listener);
    }

    /* C6 (0.9.66, 2026-11-29 车测)：焦点看门狗。车测发现引擎并非每句播报后都调
       abandomFocus——播报被中断/连续播报收尾等路径会漏释放，请求残留在焦点栈顶
       (GAIN_TRANSIENT_MAY_DUCK)，音乐被持续 duck 且无法自愈（0.9.65 实测"压低
       回不来")。这里在每次请求成功后挂一个 30 秒看门狗：若到时该请求仍是当前
       持有者（引擎没释放），主动 abandon，保证最坏情况也只有一句超长播报期间
       短暂压低，不会再永久压住音乐。 */
    private void scheduleFocusWatchdog(final AudioFocusRequest req) {
        try {
            if (this.mFocusHandler == null) {
                this.mFocusHandler = new Handler(Looper.getMainLooper());
            }
            this.mFocusHandler.removeCallbacksAndMessages(null);
            this.mFocusHandler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (JILI_AndroidO_InteractionImpl.this.mAudioManager != null
                                && JILI_AndroidO_InteractionImpl.this.mFocusRequest == req) {
                            Log.d(TAG, "focus watchdog: abandoning stale focus request");
                            JILI_AndroidO_InteractionImpl.this.mAudioManager
                                    .abandonAudioFocusRequest(req);
                            JILI_AndroidO_InteractionImpl.this.mFocusRequest = null;
                        }
                    } catch (Throwable t) {
                        Log.w(TAG, "focus watchdog release failed", t);
                    }
                }
            }, FOCUS_WATCHDOG_MS);
        } catch (Throwable t) {
            Log.w(TAG, "scheduleFocusWatchdog failed", t);
        }
    }

    private void cancelFocusWatchdog() {
        try {
            if (this.mFocusHandler != null) {
                this.mFocusHandler.removeCallbacksAndMessages(null);
            }
        } catch (Throwable t) {
            Log.w(TAG, "cancelFocusWatchdog failed", t);
        }
    }

    @Override
    public void abandomFocus(int audioType) {
        try {
            if (Build.VERSION.SDK_INT >= 26 && this.mAudioManager != null && this.mFocusRequest != null) {
                this.mAudioManager.abandonAudioFocusRequest(this.mFocusRequest);
                this.mFocusRequest = null;
                cancelFocusWatchdog();
                return;
            }
        } catch (Throwable t) {
            Log.w(TAG, "abandomFocus failed", t);
        }
        super.abandomFocus(audioType);
    }

    private void registerAccStratusChange() {
        if (AccPower.direct()) return;
        if (this.vehicleAPI != null) {
            try {
                this.dashboard = this.vehicleAPI.getDashboard();
            } catch (Throwable t) {
                Log.w(TAG, "getDashboard(sdk) failed", t);
            }
        }
        this.dashboardHintObserver = new IDashboard.IDashboardHintObserver() {
            @Override
            public void onDashboardHintChanged(int i, int i2) {
                Log.d(TAG, "onDashboardHintChanged hintId=" + i + " status=" + i2);
                try {
                    if (i == 2097408 && i2 == 2097411) {
                        AndroidProtocolExe.nativeAccOn(0, false);
                    } else if (i == 2097408 && i2 == 2097414) {
                        AndroidProtocolExe.nativeAccOn(0, true);
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "nativeAccOn failed", t);
                }
            }
        };
        if (this.dashboard != null) {
            try {
                this.dashboard.attachDashboardHintChangeObserver(this.dashboardHintObserver);
            } catch (Throwable t) {
                Log.w(TAG, "attachDashboardHintChangeObserver failed", t);
            }
        }
    }

    private void unregisterAccStratusChange() {
        if (AccPower.direct()) return;
        if (this.vehicleAPI != null) {
            try {
                this.dashboard = this.vehicleAPI.getDashboard();
            } catch (Throwable t) {
                Log.w(TAG, "getDashboard(sdk) failed", t);
            }
        }
        if (this.dashboard != null && this.dashboardHintObserver != null) {
            this.dashboard.detachDashboardHintChangeObserver(this.dashboardHintObserver);
        }
    }

    @Override
    public void registerSystemCall() {
        try {
            initVehicleApi();
        } catch (Throwable t) {
            Log.w(TAG, "initVehicleApi failed", t);
        }
        super.registerSystemCall();
        try {
            String saved = readUidFile();
            if (saved != null && saved.length() > 0) {
                this.uuid = saved;
                Log.d(TAG, "ecarxId from file=" + saved);
            }
        } catch (Throwable t) {
            Log.w(TAG, "readUidFile failed", t);
        }
    }

    @Override
    public void DeviceApiInitSuccess() {
        try {
            if (this.mDeviceAPI != null) {
                createIEcarxIdWatcher();
                this.mDeviceAPI.attachEcarxIdWatcher((IEcarxIdWatcher) this.mEcarxIdWatcher);
                Log.d(TAG, "attachEcarxIdWatcher");
            }
        } catch (Throwable t) {
            Log.w(TAG, "DeviceApiInitSuccess failed", t);
        }
    }

    private void createIEcarxIdWatcher() {
        this.mEcarxIdWatcher = new IEcarxIdWatcher() {
            @Override
            public void onChanged(String str, int i) {
                Log.d(TAG, "ecarxid=" + str + " errorcode=" + i);
                if (!TextUtils.isEmpty(str)) {
                    JILI_AndroidO_InteractionImpl.this.uuid = str;
                    JILI_AndroidO_InteractionImpl.this.writeUidFile(str);
                }
            }
        };
    }

    private void initVehicleApi() {
        Log.d(TAG, "initVehicleApi");
        try {
            this.vehicleAPI = VehicleAPI.get(this.mContext);
            this.vehicleAPI.init(this.mContext, new ECarXApiClient.Callback() {
                @Override
                public void onAPIReady(boolean z) {
                    Log.d(TAG, "initVehicleApi onAPIReady=" + z);
                    JILI_AndroidO_InteractionImpl.this.registerAccStratusChange();
                    JILI_AndroidO_InteractionImpl.this.getEnergyType();
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "initVehicleApi failed", t);
        }
    }

    private void getEnergyType() {
        try {
            int energyType = 0;
            if (this.vehicleAPI != null && Build.VERSION.SDK_INT >= 26) {
                ICarInfo carInfo = this.vehicleAPI.getCarInfo();
                if (carInfo != null) {
                    int carInfoInt = carInfo.getCarInfoInt(1049088);
                    Log.d(TAG, "systemEnergyType=" + carInfoInt);
                    energyType = (1049091 == carInfoInt) ? 2 : 0;
                }
            }
            Log.d(TAG, "powerType=" + energyType);
            AndroidProtocolExe.setVehicleInfo(null, null, null, null, 0.0d, 0.0d, 0, energyType);
        } catch (Throwable t) {
            Log.w(TAG, "getEnergyType failed", t);
        }
    }

    @Override
    public AudioAttributes getCustomAudioAttribute(int i, AudioAttributes audioAttributes) {
        try {
            if (Build.VERSION.SDK_INT >= 21) {
                Log.d(TAG, "getCustomAudioAttribute playerId=" + i);
                if (i == 2) {
                    return new AudioAttributes.Builder().setUsage(5).setContentType(4).build();
                }
                return new AudioAttributes.Builder().setUsage(12).setContentType(20).build();
            }
        } catch (Throwable t) {
            Log.w(TAG, "getCustomAudioAttribute failed", t);
        }
        return super.getCustomAudioAttribute(i, audioAttributes);
    }

    @Override
    protected String getUUID() {
        if (this.uuid != null && this.uuid.length() > 0) {
            return this.uuid;
        }
        return super.getUUID();
    }

    private void startConnectCarVolume() {
        try {
            if (this.mCar != null && !this.mCar.isConnected()) {
                Log.d(TAG, "carservice start connect");
                this.mCar.connect();
            }
        } catch (Throwable t) {
            Log.w(TAG, "startConnectCarVolume failed", t);
        }
    }

    @Override
    public int getSystemMaxVolume() {
        try {
            if (this.mCarAudioManager != null) {
                int v = this.mCarAudioManager.getGroupMaxVolume(this.mVolumeGroupId);
                Log.d(TAG, "getSystemMaxVolume=" + v);
                return v;
            }
        } catch (Throwable t) {
            Log.w(TAG, "getSystemMaxVolume failed", t);
        }
        return super.getSystemMaxVolume();
    }

    @Override
    public int getSystemVolume() {
        try {
            if (this.mCarAudioManager != null) {
                int v = this.mCarAudioManager.getGroupVolume(this.mVolumeGroupId);
                Log.d(TAG, "getSystemVolume=" + v);
                return v;
            }
        } catch (Throwable t) {
            Log.w(TAG, "getSystemVolume failed", t);
        }
        return super.getSystemVolume();
    }

    @Override
    public void setSystemVolume(int i, int i2) {
        try {
            if (this.mCarAudioManager != null) {
                this.mCarAudioManager.setGroupVolume(this.mVolumeGroupId, i, 0);
                Log.d(TAG, "setGroupVolume groupId=" + this.mVolumeGroupId + " value=" + i);
                return;
            }
        } catch (Throwable t) {
            Log.w(TAG, "setSystemVolume failed", t);
        }
        super.setSystemVolume(i, i2);
    }

    private void cleanupAudioManager() {
        try {
            if (this.mCarAudioManager != null) {
                this.mCarAudioManager.unregisterVolumeCallback(this.mVolumeChangeCallback.asBinder());
            }
        } catch (Throwable t) {
            Log.w(TAG, "unregisterVolumeCallback failed", t);
        }
        try {
            if (this.mCar != null) {
                this.mCar.disconnect();
            }
        } catch (Throwable t) {
            Log.w(TAG, "Car.disconnect failed", t);
        }
    }
}
