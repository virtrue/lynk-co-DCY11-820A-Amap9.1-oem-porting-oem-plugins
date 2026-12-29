import android.app.UiModeManager;
import android.content.Context;
import android.database.ContentObserver;
import android.os.Handler;
import android.provider.Settings;
import android.util.Log;
import com.autonavi.amapauto.jni.protocol.AndroidProtocolExe;

/**
 * DCY11 通道链 9.1 移植 · 车型叶子层（四层第 4 层）。
 * 源自 4.3 LG_DCY11_InteractionImpl，逐字平移，裁剪点：
 *  - getIntValue 30002=64 / 30004=152 已平移，由 BuildFlag.STATUS_BAR_IMMERSIVE 门控
 *    （B 版不返回；A 版返回，FuncConfig 侧 DysmorphismInfo 同步由构建脚本改 '0,64,0,152'）
 *  - setStatusBarDayNightMode 平移（LIGHT_STATUS_BAR 图标深浅，A 版透明状态下才有视觉效果）
 */
public class LG_DCY11_InteractionImpl extends ECARX_Default_InteractionImpl {
    private static final String CAR_TYPE = "DCY11";
    public static final String P_CODE = "XI2829D";
    private static final String TAG = "LG_DCY11_91";
    private static final int LCD_DISPLAY_MODE_NIGHT = 2;

    private UiModeManager mUiModeManager;

    private final ContentObserver contentObserver = new ContentObserver(new Handler()) {
        @Override
        public void onChange(boolean z) {
            super.onChange(z);
            int i;
            try {
                i = Settings.Secure.getInt(
                        LG_DCY11_InteractionImpl.this.mContext.getContentResolver(), "ui_night_mode");
            } catch (Settings.SettingNotFoundException e) {
                i = 1;
            }
            Log.d(TAG, "ui_night_mode changed, mode=" + i);
            try {
                AndroidProtocolExe.setHeadLampStatus(0, i == LCD_DISPLAY_MODE_NIGHT ? 0 : 1);
            } catch (Throwable t) {
                Log.w(TAG, "setHeadLampStatus failed", t);
            }
        }
    };

    public static String getCarType() {
        return CAR_TYPE;
    }

    public LG_DCY11_InteractionImpl(Context context) {
        super(context);
    }

    @Override
    public void registerSystemCall() {
        try {
            registerDayNidght();
            this.mUiModeManager = (UiModeManager) this.mContext.getSystemService("uimode");
        } catch (Throwable t) {
            Log.w(TAG, "registerDayNidght failed", t);
        }
        super.registerSystemCall();
        try { AccObserve.start(this, this.mContext); }
        catch (RuntimeException | LinkageError e) { Log.w("DCYAcc1", "start unavailable"); }
    }

    @Override
    public boolean cleanup() {
        try { AccObserve.stop(this); }
        catch (RuntimeException | LinkageError e) { Log.w("DCYAcc1", "stop unavailable"); }
        this.mUiModeManager = null;
        try {
            unregisterDayNidght();
        } catch (Throwable t) {
            Log.w(TAG, "unregisterDayNidght failed", t);
        }
        return super.cleanup();
    }

    @Override
    public boolean getBooleanValue(int i) {
        switch (i) {
            case 10002 /* GET_IS_DYSMORPHISM_STATE */:
            case 10030 /* IS_FRONT_END_FUSION_BY_SYSTEM */:
                return true;
            default:
                return super.getBooleanValue(i);
        }
    }

    @Override
    public int getIntValue(int i) {
        if (i == 10012 /* GET_HEAD_LAMPS_ON */) {
            if (this.mUiModeManager != null) {
                try {
                    int nightMode = this.mUiModeManager.getNightMode();
                    Log.d(TAG, "uimode getNightMode=" + nightMode);
                    return nightMode != LCD_DISPLAY_MODE_NIGHT ? 0 : 1;
                } catch (Throwable t) {
                    Log.w(TAG, "getNightMode failed", t);
                }
            }
            return super.getIntValue(i);
        }
        /* L1 避让值（A 版 BuildFlag.STATUS_BAR_IMMERSIVE=true 生效）：
           30002=64 顶边让系统状态栏、30004=152 底边让系统 dock（4.3 原值）。
           注意 dysmorphism 三层优先级 通道zo＞FuncConfig＞通道int——A 版构建脚本
           同时把 FuncConfig DysmorphismInfo 改 '0,64,0,152'（生效主力），此处为
           直读 int 的消费路径兜底。 */
        if (BuildFlag.STATUS_BAR_IMMERSIVE) {
            if (i == 30002 /* GET_DYSMORPHISM_TOP */) {
                return 64;
            }
            if (i == 30004 /* GET_DYSMORPHISM_BOTTOM */) {
                return 152;
            }
        }
        return super.getIntValue(i);
    }

    @Override
    public String getStringValue(int i) {
        if (i == 15111 /* GET_EXTENAL_CUSTOM_ID */) {
            return "C04010181092";
        }
        return super.getStringValue(i);
    }

    @Override
    public void setStatusBarDayNightMode(final android.view.Window window, final boolean z) {
        try {
            new Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    try {
                        Log.d(TAG, "notifyStatusBarDayNightMode isNight=" + z);
                        int systemUiVisibility = window.getDecorView().getSystemUiVisibility();
                        int i;
                        if (z) {
                            i = systemUiVisibility & (~8192);
                        } else {
                            i = systemUiVisibility | 8192;
                        }
                        window.getDecorView().setSystemUiVisibility(i);
                    } catch (Throwable t) {
                        Log.w(TAG, "setStatusBarDayNightMode failed", t);
                    }
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "setStatusBarDayNightMode post failed", t);
        }
    }

    @Override
    public void onGkuiDayNightChange(int i) {
        /* 4.3 同名空覆写：DCY11 用 ui_night_mode observer，不用 IDayNightMode 回调驱动 */
    }

    private void registerDayNidght() {
        Log.d(TAG, "registerDayNidght");
        if (this.mContext != null && this.mContext.getContentResolver() != null) {
            this.mContext.getContentResolver().registerContentObserver(
                    Settings.Secure.getUriFor("ui_night_mode"), false, this.contentObserver);
        }
    }

    private void unregisterDayNidght() {
        if (this.mContext != null && this.mContext.getContentResolver() != null) {
            this.mContext.getContentResolver().unregisterContentObserver(this.contentObserver);
        }
    }
}
