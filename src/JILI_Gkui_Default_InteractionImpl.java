import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.text.format.Time;
import android.util.Log;
import android.view.Window;
import com.autonavi.amapauto.business.dr.DrFrontFusionParam;
import com.autonavi.amapauto.business.factory.preassemble.geely.bean.EleLimit;
import com.autonavi.amapauto.business.factory.preassemble.geely.bean.JctWay;
import com.autonavi.amapauto.business.factory.preassemble.geely.bean.RoadInfo;
import com.autonavi.amapauto.business.factory.preassemble.geely.bean.SpeedLimit;
import com.autonavi.amapauto.jni.AndroidDriveNavigation;
import com.autonavi.amapauto.jni.protocol.AndroidProtocolExe;
import com.autonavi.amapauto.jni.protocol.data.PowerInfoData;
import com.autonavi.amapauto.location.model.GPSDatetime;
import com.autonavi.amapauto.location.model.LocDrPos;
import com.autonavi.amapauto.location.model.LocFeedbackNode;
import com.autonavi.amapauto.location.model.LocMMFeedbackInfo;
import com.autonavi.amapauto.location.model.LocMountAngle;
import com.autonavi.amapauto.location.model.LocViaductValid;
import com.ecarx.sdk.device.DeviceAPI;
import com.ecarx.sdk.device.daynightmode.IDayNightMode;
import com.ecarx.sdk.openapi.ECarXApiClient;
import com.ecarx.xui.adaptapi.navigation.INavigation;
import com.ecarx.xui.adaptapi.navigation.Navigation;
import com.ecarx.xui.adaptapi.navigation.dr.IDrAutoByFwk;
import com.ecarx.xui.adaptapi.navigation.dr.IDrAutoByMap;
import com.ecarx.xui.adaptapi.navigation.dr.IDrAPInfo;
import com.ecarx.xui.adaptapi.navigation.dr.IDrFeedback;
import com.ecarx.xui.adaptapi.navigation.speed.ISpeed;
import com.ecarx.xui.adaptapi.navigation.speed.ISpeedCallback;
import com.ecarx.xui.adaptapi.vehicle.Vehicle;
import com.ecarx.xui.adaptapi.vehicle.dashboard.IDashboard;
import com.ecarx.xui.adaptapi.vehicle.sensor.ISensor;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.HashMap;

/**
 * DCY11 通道链 9.1 移植 · Gkui 基类（四层第 1 层）。
 * 源自 4.3 JILI_Gkui_Default_InteractionImpl（方法体逐字平移），按方案 v2 裁剪：
 *  - 删 initUserApi / getCarEnterpriseUserInfo / getTSPEnvType（GKUI 账号互通不做）
 *  - 删 initPolicyApi / getStringValue 40004/40005 / getUsbUpdataPath（存储策略搁置）
 *  - setImmersiveMode（L4-3 状态栏透明）已平移，由 BuildFlag.STATUS_BAR_IMMERSIVE 门控；
 *    getIntValue 30007（PolicyAPI 音频流）仍搁置
 *  - 删 registerDrListener / Pos_Type 死码（4.3 上 isUseGkuiDrMode()=false 永不生效），
 *    mDrAutoByMap 改为 initGKUI 中无条件取句柄，仅供 getMountAngleInfo 使用
 *  - 0.9.5：registerFrontFusionListener 修复——4.3/6.1 原版均为使用点懒取+仅在
 *    ==null 分支内注册；移植适配曾在 initGKUI 预赋值该句柄，导致前融合 DR 监听
 *    永不挂上；改为句柄非空时也注册（恢复原版行为语义，日志判据
 *    "register front fusion listener"；溯源勘误见构建记录 §14）
 *  - Context 由构造函数注入（替代 4.3 的 fs.a().c()）
 *  - 日志改用 android.util.Log；TaskManager.post 改为主线程 Handler
 *  - ecarx uuid 落盘路径改为 app 私有目录（替代 4.3 AdapterStorageUtil）
 */
public class JILI_Gkui_Default_InteractionImpl extends tj {
    public static final int LCD_DISPLAY_MODE_NIGHT = 2;
    private static final String TAG = "JILI_Gkui_Impl_91";
    /* ErrorCode.SENSOR_PRESS_UPDATE_ERROR / SENSOR_GYRO_TIMESTAMP_ERROR (4.3) */
    private static final int DATA_TYPE_DR = 512;

    protected DeviceAPI mDeviceAPI;
    protected Vehicle mVehicle;
    protected ISpeed mSpeedControl;
    protected ISensor mSensor;
    protected boolean mIsNightMode = false;
    protected Window mWindow;
    protected final Context mContext;
    private IDrAutoByFwk mDrAutoByFwk;
    private IDrAutoByMap mDrAutoByMap;
    private IDrFeedback.LocFeedbackNode[] mLocFeedbackNodes;
    private LocMountAngle mLocMountAngle;
    private Object mOnFrontFusionListener;
    private final DrFrontFusionParam mDrFrontFusionParam = new DrFrontFusionParam();
    private final HashMap<String, IDrAutoByFwk.IDrPos> mDrPosList = new HashMap<>();
    /* xui 仪表 ACC 监听（Gkui 路线）；JILI_AndroidO 另有 sdk DashboardHint 路线，双保险 */
    private IDashboard mXuiDashboard;
    private Object accChange;

    IDayNightMode.IDayNightChangeCallBack cb = new IDayNightMode.IDayNightChangeCallBack() {
        @Override
        public void onDayNightModeChange(int i) {
            Log.d(TAG, "onDayNightModeChange i=" + i);
            onGkuiDayNightModeChange(i);
        }

        @Override
        public void onDayNightChanged(int i) {
            Log.d(TAG, "onDayNightChanged i=" + i);
            onGkuiDayNightChange(i);
        }
    };

    private final ISpeedCallback mSpeedCallback = new ISpeedCallback() {
        @Override
        public void onSpeedDownReminder(int i) {
            Log.d(TAG, "onSpeedDownReminder reason=" + i);
        }

        @Override
        public void onSpeedLimitEnableChanged(boolean z) {
            Log.d(TAG, "onSpeedLimitEnableChanged enable=" + z);
            try {
                AndroidDriveNavigation.nativeSetISLState(z);
            } catch (Throwable t) {
                Log.w(TAG, "nativeSetISLState failed", t);
            }
        }

        @Override
        public void onTsrSpeedLimit(int i) {
            Log.d(TAG, "onTsrSpeedLimit value=" + i);
        }
    };

    public JILI_Gkui_Default_InteractionImpl(Context context) {
        this.mContext = context != null ? context.getApplicationContext() : null;
    }

    private static void post(Runnable r) {
        try {
            new Handler(Looper.getMainLooper()).post(r);
        } catch (Throwable t) {
            Log.w(TAG, "post failed", t);
        }
    }

    private void registerLcdDisplayModeChangeCallback() {
        try {
            if (this.mDeviceAPI != null && this.mDeviceAPI.getDayNightMode() != null) {
                this.mDeviceAPI.getDayNightMode().registerDayNightModeCallBack(this.cb);
            }
        } catch (Throwable t) {
            Log.w(TAG, "registerLcdDisplayModeChangeCallback failed", t);
        }
    }

    private void unregisterLcdDisplayModeChangeCallback() {
        try {
            if (this.mDeviceAPI != null && this.mDeviceAPI.getDayNightMode() != null) {
                this.mDeviceAPI.getDayNightMode().unregisterDayNigntModeCallBack(this.cb);
            }
        } catch (Throwable t) {
            Log.w(TAG, "unregisterLcdDisplayModeChangeCallback failed", t);
        }
    }

    protected void onGkuiDayNightModeChange(int i) {
    }

    public void onGkuiDayNightChange(int i) {
        try {
            AndroidProtocolExe.setHeadLampStatus(0, i == LCD_DISPLAY_MODE_NIGHT ? 0 : 1);
        } catch (Throwable t) {
            Log.w(TAG, "setHeadLampStatus failed", t);
        }
    }

    @Override
    public boolean startup() {
        super.startup();
        registerSystemCall();
        return true;
    }

    public void initDeviceApi() {
        Log.d(TAG, "initDeviceApi");
        try {
            this.mDeviceAPI = DeviceAPI.get(this.mContext);
            this.mDeviceAPI.init(this.mContext, new ECarXApiClient.Callback() {
                @Override
                public void onAPIReady(boolean z) {
                    Log.d(TAG, "initDeviceApi onAPIReady=" + z);
                    registerLcdDisplayModeChangeCallback();
                    DeviceApiInitSuccess();
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "initDeviceApi failed", t);
        }
        if (this.mDeviceAPI == null) {
            try {
                this.mDeviceAPI = DeviceAPI.createDeviceAPI(this.mContext);
            } catch (Throwable t) {
                Log.w(TAG, "createDeviceAPI failed", t);
            }
        }
        registerLcdDisplayModeChangeCallback();
    }

    public void DeviceApiInitSuccess() {
    }

    public void initGKUI() {
        try {
            if (this.mVehicle == null) {
                this.mVehicle = Vehicle.create(this.mContext);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Vehicle.create failed", t);
        }
        if (this.mVehicle != null) {
            try {
                this.mXuiDashboard = this.mVehicle.getDashboard();
            } catch (Throwable t) {
                Log.w(TAG, "getDashboard failed", t);
            }
            try {
                this.mSensor = this.mVehicle.getSensorManager();
            } catch (Throwable t) {
                Log.w(TAG, "getSensorManager failed", t);
            }
        }
        try {
            registerAccStratusChange();
        } catch (Throwable t) {
            Log.w(TAG, "registerAccStratusChange failed", t);
        }
        try {
            INavigation create = Navigation.create(this.mContext);
            if (create != null) {
                this.mSpeedControl = create.getSpeedInfo();
                this.mDrAutoByFwk = create.getDrAutoByFwk();
                this.mDrAutoByMap = create.getDrAutoByMap();
            }
            if (this.mSpeedControl != null) {
                this.mSpeedControl.registerSpeedCallback(this.mSpeedCallback);
            }
            Log.d(TAG, "initGKUI speedControl=" + this.mSpeedControl
                    + " drFwk=" + this.mDrAutoByFwk + " drMap=" + this.mDrAutoByMap);
        } catch (Throwable t) {
            Log.w(TAG, "initGKUI navigation failed", t);
        }
    }

    public void registerSystemCall() {
        Log.d(TAG, "registerSystemCall");
        initDeviceApi();
        initGKUI();
        try {
            registerFrontFusionListener();
        } catch (Throwable t) {
            Log.w(TAG, "registerFrontFusionListener failed", t);
        }
    }

    @Override
    public LocMountAngle getMountAngleInfo() {
        try {
            IDrAPInfo drLatestInfo;
            if (this.mDrAutoByMap != null
                    && (drLatestInfo = this.mDrAutoByMap.getDrLatestInfo(4)) != null
                    && drLatestInfo.getMountAngle() != null) {
                IDrAPInfo.IMountAngle mountAngle = drLatestInfo.getMountAngle();
                float yawMountAngle = mountAngle.getYawMountAngle();
                float pitchMountAngle = mountAngle.getPitchMountAngle();
                float rollMountAngle = mountAngle.getRollMountAngle();
                Log.d(TAG, "mountAngle yaw=" + yawMountAngle + " pitch=" + pitchMountAngle
                        + " roll=" + rollMountAngle);
                if (this.mLocMountAngle == null) {
                    this.mLocMountAngle = new LocMountAngle();
                    this.mLocMountAngle.isValid = true;
                    this.mLocMountAngle.yaw = yawMountAngle;
                    this.mLocMountAngle.pitch = pitchMountAngle;
                    this.mLocMountAngle.roll = rollMountAngle;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "getMountAngleInfo failed", t);
        }
        LocMountAngle mine = this.mLocMountAngle;
        if (mine != null) {
            return mine;
        }
        return super.getMountAngleInfo();
    }

    private void registerFrontFusionListener() {
        if (!getBooleanValue(10030 /* IS_FRONT_END_FUSION_BY_SYSTEM */)) {
            return;
        }
        this.mOnFrontFusionListener = new IDrAutoByFwk.IDrPosListener() {
            @Override
            public void onDrPosChanged(IDrAutoByFwk.IDrPos iDrPos) {
                Log.d("FrontFusion", "onDrPosChanged size=" + mDrPosList.size()
                        + " time=" + (iDrPos != null ? iDrPos.getTicktime() : -1L));
                if (iDrPos == null) {
                    return;
                }
                if (mDrPosList.size() <= 3600) {
                    synchronized (mDrPosList) {
                        mDrPosList.put(String.valueOf(iDrPos.getTicktime()), iDrPos);
                    }
                }
                parseFrontdata(mDrFrontFusionParam, iDrPos);
            }
        };
        if (this.mDrAutoByFwk == null) {
            try {
                INavigation create = Navigation.create(this.mContext);
                if (create != null) {
                    this.mDrAutoByFwk = create.getDrAutoByFwk();
                }
            } catch (Throwable t) {
                Log.w(TAG, "DrAutoByFwk create failed", t);
            }
        }
        /* 0.9.5 修复：移植适配曾在 initGKUI 预取 DrAutoByFwk/Map（4.3/6.1 原版均为
           使用点懒取，注册只在 ==null 分支内成立），导致监听器永不挂上
           （0.9.3/0.9.4 车机日志实证 0 条 FrontFusion）。改为非空也注册，
           恢复原版行为语义。溯源勘误见构建记录 §14。 */
        try {
            if (this.mDrAutoByFwk != null) {
                this.mDrAutoByFwk.registerListener(
                        (IDrAutoByFwk.IDrPosListener) this.mOnFrontFusionListener);
                Log.d(TAG, "register front fusion listener");
            }
        } catch (Throwable t) {
            Log.w(TAG, "register front fusion listener failed", t);
        }
    }

    private void parseFrontdata(DrFrontFusionParam param, IDrAutoByFwk.IDrPos pos) {
        if (pos == null || param == null) {
            return;
        }
        param.speed = pos.getSpeed();
        param.tickTime = pos.getTicktime();
        param.ns = pos.getNS();
        param.ew = pos.getEW();
        param.satnum = pos.getSatNum();
        param.hdop = pos.getHdop();
        param.gpsStatus = pos.getGPSStatus();
        param.posAcc = pos.getPosAcc();
        param.courseAcc = pos.getCourseAcc();
        param.speedAcc = pos.getSpeedAcc();
        param.drStatus = pos.getDRStatus();
        param.moveStatus = pos.getMoveStatus();
        param.isDeltaAltValid = pos.isDeltaAltValid();
        param.deltaAlt = pos.getDeltaAlt();
        param.isDeltaAltAccValid = pos.isDeltaAltAccValid();
        param.deltaAltAcc = pos.getDeltaAltAcc();
        param.isSlopeValueValid = pos.isSlopeValueValid();
        param.slopeValue = pos.getSlopeValue();
        param.isSlopeAccValid = pos.isSlopeAccValid();
        param.slopeAcc = pos.getSlopeAcc();
        param.isMoveDistValid = pos.isMoveDistValid();
        param.moveDist = pos.getMoveDist();
    }

    @Override
    public String getMapMatchFeedbackInfo(final LocMMFeedbackInfo locMMFeedbackInfo) {
        try {
            if (locMMFeedbackInfo == null) {
                Log.d("FrontFusion", "getMapMatchFeedbackInfo: null");
                return null;
            }
            java.util.List<LocFeedbackNode> list = locMMFeedbackInfo.feedbackNodes;
            if (list == null || list.isEmpty()) {
                return null;
            }
            int size = list.size();
            this.mLocFeedbackNodes = new IDrFeedback.LocFeedbackNode[size];
            for (int i = 0; i < size; i++) {
                final LocFeedbackNode locFeedbackNode = list.get(i);
                final com.autonavi.amapauto.common.Coord3DDouble deltaPoint =
                        locFeedbackNode.deltaPoint;
                this.mLocFeedbackNodes[i] = new IDrFeedback.LocFeedbackNode() {
                    @Override
                    public int getLon() {
                        return deltaPoint != null ? (int) deltaPoint.lon : 0;
                    }

                    @Override
                    public int getLat() {
                        return deltaPoint != null ? (int) deltaPoint.lat : 0;
                    }

                    @Override
                    public int getZLevel() {
                        return deltaPoint != null ? (int) deltaPoint.z : 0;
                    }

                    @Override
                    public float getRoadAZi() {
                        return locFeedbackNode.roadAzi;
                    }

                    @Override
                    public float getProbability() {
                        return locFeedbackNode.probability;
                    }

                    @Override
                    public int getFeedbackType() {
                        return converFeedBackType(locFeedbackNode.type);
                    }

                    @Override
                    public int getRoadWidth() {
                        return locFeedbackNode.roadWidth;
                    }
                };
            }
            Log.d("FrontFusion", "getMapMatchFeedbackInfo ticktime=" + locMMFeedbackInfo.ticktime
                    + " count=" + locMMFeedbackInfo.count);
            final IDrAutoByFwk.IDrPos origin;
            synchronized (this.mDrPosList) {
                origin = this.mDrPosList.get(String.valueOf(locMMFeedbackInfo.ticktime));
            }
            if (origin != null && this.mDrAutoByFwk != null) {
                this.mDrAutoByFwk.updateFeedback(origin, new IDrFeedback() {
                    @Override
                    public int getCount() {
                        return locMMFeedbackInfo.count;
                    }

                    @Override
                    public long getTicktime() {
                        return locMMFeedbackInfo.ticktime;
                    }

                    @Override
                    public double toRoadStartDist() {
                        return locMMFeedbackInfo.toRoadStartDist;
                    }

                    @Override
                    public double toRoadEndDist() {
                        return locMMFeedbackInfo.toRoadEndDist;
                    }

                    @Override
                    public IDrFeedback.LocFeedbackNode[] getFeedbackNode() {
                        return mLocFeedbackNodes;
                    }
                });
                synchronized (this.mDrPosList) {
                    this.mDrPosList.remove(String.valueOf(locMMFeedbackInfo.ticktime));
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "getMapMatchFeedbackInfo failed", t);
        }
        return null;
    }

    private int converFeedBackType(int i) {
        return i;
    }

    @Override
    public LocDrPos getLocationInfo(Location location) {
        if (location == null) {
            return null;
        }
        try {
            double longitude = location.getLongitude();
            double latitude = location.getLatitude();
            double altitude = location.getAltitude();
            float bearing = location.getBearing();
            long time = location.getTime();
            float speed = location.getSpeed();
            int gpsTimeOffsetHours = 0;
            try {
                gpsTimeOffsetHours = bq.i().a();
            } catch (Throwable t) {
                Log.w(TAG, "gpsTimeOffset read failed", t);
            }
            long a = time + (gpsTimeOffsetHours * 60L * 60L * 1000L);
            long elapsedRealtime = SystemClock.elapsedRealtime();
            byte ns = 78;   /* 'N' */
            byte ew = 69;   /* 'E' */
            int satNum = 0;
            float hdop = -1.0f;
            float vdop = -1.0f;
            float pdop = -1.0f;
            byte gpsStatus = 65; /* 'A' */
            float accuracy = location.getAccuracy();
            float courseAcc = 0.0f;
            float altAcc = 0.0f;
            float speedAcc = 0.0f;
            int drStatus = 2;
            int moveStatus = 0;
            boolean isDeltaAltValid = false;
            float deltaAlt = 0.0f;
            boolean isDeltaAltAccValid = false;
            float deltaAltAcc = 0.0f;
            boolean isSlopeValueValid = false;
            float slopeValue = 0.0f;
            boolean isSlopeAccValid = false;
            float slopeAcc = 0.0f;
            boolean isMoveDistValid = false;
            double moveDist = 0.0d;
            if (location.getProvider() == null || !location.getProvider().equals("network")) {
                DrFrontFusionParam p = this.mDrFrontFusionParam;
                if (p != null) {
                    speed = p.speed;
                    a = time + (gpsTimeOffsetHours * 60L * 60L * 1000L);
                    elapsedRealtime = p.tickTime;
                    ns = getLocationString2Byte(p.ns, (byte) 78);
                    ew = getLocationString2Byte(p.ew, (byte) 69);
                    satNum = p.satnum;
                    hdop = p.hdop;
                    gpsStatus = getLocationString2Byte(p.gpsStatus, (byte) 65);
                    accuracy = p.posAcc;
                    courseAcc = p.courseAcc;
                    altAcc = p.altAcc;
                    speedAcc = p.speedAcc;
                    drStatus = p.drStatus;
                    moveStatus = p.moveStatus;
                    isDeltaAltValid = p.isDeltaAltValid;
                    deltaAlt = p.deltaAlt;
                    isDeltaAltAccValid = p.isDeltaAltAccValid;
                    deltaAltAcc = p.deltaAltAcc;
                    isSlopeValueValid = p.isSlopeValueValid;
                    slopeValue = p.slopeValue;
                    isSlopeAccValid = p.isSlopeAccValid;
                    slopeAcc = p.slopeAcc;
                    isMoveDistValid = p.isMoveDistValid;
                    moveDist = p.moveDist;
                }
            }
            Time time3 = new Time();
            time3.set(a);
            GPSDatetime gPSDatetime = new GPSDatetime();
            gPSDatetime.year = time3.year;
            gPSDatetime.month = time3.month + 1;
            gPSDatetime.day = time3.monthDay;
            gPSDatetime.hour = time3.hour;
            gPSDatetime.minute = time3.minute;
            gPSDatetime.second = time3.second;
            LocDrPos locDrPos = new LocDrPos();
            locDrPos.dateTime = gPSDatetime;
            locDrPos.dataType = DATA_TYPE_DR;
            locDrPos.stLat = latitude;
            locDrPos.stLon = longitude;
            locDrPos.alt = (float) altitude;
            locDrPos.speed = speed;
            locDrPos.tickTime = elapsedRealtime;
            locDrPos.NS = ns;
            locDrPos.EW = ew;
            locDrPos.satNum = satNum;
            locDrPos.hdop = hdop;
            locDrPos.vdop = vdop;
            locDrPos.pdop = pdop;
            locDrPos.gpsStatus = gpsStatus;
            locDrPos.moveStatus = moveStatus;
            locDrPos.drType = drStatus;
            LocViaductValid locViaductValid = new LocViaductValid();
            locViaductValid.deltaAlt = isDeltaAltValid;
            locViaductValid.deltaAltAcc = isDeltaAltAccValid;
            locViaductValid.slopeValue = isSlopeValueValid;
            locViaductValid.slopeAcc = isSlopeAccValid;
            locViaductValid.moveDist = isMoveDistValid;
            locDrPos.validField = locViaductValid;
            locDrPos.deltaAlt = deltaAlt;
            locDrPos.deltaAltAcc = deltaAltAcc;
            locDrPos.slopeValue = slopeValue;
            locDrPos.slopeAcc = slopeAcc;
            locDrPos.moveDist = moveDist;
            locDrPos.posAcc = accuracy;
            locDrPos.courseAcc = courseAcc;
            locDrPos.altAcc = altAcc;
            locDrPos.speedAcc = speedAcc;
            locDrPos.course = bearing;
            DcySpeed.accept(location);
            return locDrPos;
        } catch (Throwable t) {
            Log.w(TAG, "getLocationInfo failed", t);
            return null;
        }
    }

    private static byte getLocationString2Byte(String str, byte b) {
        byte[] bytes;
        if (TextUtils.isEmpty(str) || (bytes = str.getBytes()) == null || bytes.length <= 0) {
            return b;
        }
        return bytes[0];
    }

    private void unRegisterFrontFusionListener() {
        try {
            if (this.mDrAutoByFwk != null) {
                this.mDrAutoByFwk.unregisterListener(
                        (IDrAutoByFwk.IDrPosListener) this.mOnFrontFusionListener);
                this.mDrAutoByFwk = null;
            }
        } catch (Throwable t) {
            Log.w(TAG, "unRegisterFrontFusionListener failed", t);
        }
    }

    public boolean isUseGkuiDrMode() {
        return false;
    }

    private void registerAccStratusChange() {
        if (AccPower.direct()) return;
        this.accChange = new IDashboard.IVehicleACCStatusObserver() {
            @Override
            public void onVehicleACCStatusChanged(int i) {
                Log.d(TAG, "xui onVehicleACCStatusChanged=" + i);
                try {
                    if (i == 1) {
                        AndroidProtocolExe.nativeAccOn(0, false);
                    } else if (i == 3) {
                        AndroidProtocolExe.nativeAccOn(0, true);
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "nativeAccOn failed", t);
                }
            }
        };
        if (this.mXuiDashboard != null) {
            this.mXuiDashboard.attachVehicleACCStatusObserver(
                    (IDashboard.IVehicleACCStatusObserver) this.accChange);
        }
    }

    private void unregisterAccStratusChange() {
        if (AccPower.direct()) return;
        try {
            if (this.mXuiDashboard != null) {
                this.mXuiDashboard.detachVehicleACCStatusObserver(
                        (IDashboard.IVehicleACCStatusObserver) this.accChange);
            }
        } catch (Throwable t) {
            Log.w(TAG, "unregisterAccStratusChange failed", t);
        }
    }

    protected String getUUID() {
        try {
            if (this.mDeviceAPI != null) {
                String xdsn = this.mDeviceAPI.getXDSN();
                Log.d(TAG, "getUUID xdsn=" + xdsn);
                return xdsn;
            }
        } catch (Throwable t) {
            Log.w(TAG, "getUUID failed", t);
        }
        return null;
    }

    @Override
    public String getStringValue(int i) {
        if (i == 40003 /* GET_DEVICE_ID */) {
            return getUUID();
        }
        if (i == 40004) { String test = Map5Route.candidate(this.mContext); if (test != null) return test; } return super.getStringValue(i);
    }

    @Override
    public int getIntValue(int i) {
        if (i == 10012 /* GET_HEAD_LAMPS_ON */) {
            try {
                if (this.mDeviceAPI != null && this.mDeviceAPI.getDayNightMode() != null) {
                    int dayNight = this.mDeviceAPI.getDayNightMode().getDayNight();
                    Log.d(TAG, "getDayNight=" + dayNight);
                    return dayNight != LCD_DISPLAY_MODE_NIGHT ? 0 : 1;
                }
            } catch (Throwable t) {
                Log.w(TAG, "getIntValue 10012 failed", t);
            }
            return super.getIntValue(i);
        }
        return super.getIntValue(i);
    }

    @Override
    public boolean cleanup() {
        unregisterLcdDisplayModeChangeCallback();
        try {
            unregisterAccStratusChange();
            unRegisterFrontFusionListener();
        } catch (Throwable t) {
            Log.w(TAG, "cleanup listeners failed", t);
        }
        try {
            if (this.mSpeedControl != null) {
                this.mSpeedControl.unregisterSpeedCallback(this.mSpeedCallback);
            }
        } catch (Throwable t) {
            Log.w(TAG, "unregisterSpeedCallback failed", t);
        }
        return super.cleanup();
    }

    @Override
    public void notifyAmapAutoState(int i) {
        super.notifyAmapAutoState(i);
        try {
            switch (i) {
                case 1:
                    AndroidProtocolExe.nativeRequestDayNightMode(-1);
                    startISLService(this.mContext);
                    return;
                case 37:
                    notifyStatusBarDayNightMode(false);
                    return;
                case 38:
                    notifyStatusBarDayNightMode(true);
                    return;
                default:
            }
        } catch (Throwable t) {
            Log.w(TAG, "notifyAmapAutoState " + i + " failed", t);
        }
    }

    public void notifyStatusBarDayNightMode(boolean z) {
        if (this.mWindow != null && this.mIsNightMode != z) {
            setStatusBarDayNightMode(this.mWindow, z);
        }
        this.mIsNightMode = z;
    }

    public void setStatusBarDayNightMode(final Window window, final boolean z) {
        post(new Runnable() {
            @Override
            public void run() {
                try {
                    Log.d(TAG, "setStatusBarDayNightMode isNight=" + z);
                    int systemUiVisibility = window.getDecorView().getSystemUiVisibility();
                    int i;
                    if (Build.VERSION.SDK_INT >= 23) {
                        if (z) {
                            i = systemUiVisibility & (~8192);
                        } else {
                            i = systemUiVisibility | 8192;
                        }
                    } else if (z) {
                        i = systemUiVisibility & (~8);
                    } else {
                        i = systemUiVisibility | 8;
                    }
                    window.getDecorView().setSystemUiVisibility(i);
                } catch (Throwable t) {
                    Log.w(TAG, "setStatusBarDayNightMode failed", t);
                }
            }
        });
    }

    /**
     * L4-3 状态栏透明（4.3 JILI_Gkui_Default_InteractionImpl:869-885 逐字平移）。
     * 旗标值换算：1=LOW_PROFILE, 256=LAYOUT_STABLE, 512=LAYOUT_HIDE_NAVIGATION
     * (ErrorCode.SENSOR_PRESS_UPDATE_ERROR), 1024=LAYOUT_FULLSCREEN,
     * 4096=IMMERSIVE_STICKY (ErrorCode.SENSOR_GYRO_TIMESTAMP_ERROR)；
     * 201326592=0x0C000000 (TRANSLUCENT_STATUS|TRANSLUCENT_NAVIGATION 清除)；
     * Integer.MIN_VALUE=0x80000000。BuildFlag.STATUS_BAR_IMMERSIVE=true 时生效。
     */
    protected void setImmersiveMode(final Window window) {
        post(new Runnable() {
            @Override
            public void run() {
                try {
                    Log.d(TAG, "setImmersiveMode");
                    window.getDecorView().setSystemUiVisibility(
                            window.getDecorView().getSystemUiVisibility()
                                    | 1 | 1024 | 256 | 4096 | 512);
                    if (Build.VERSION.SDK_INT >= 19) {
                        window.clearFlags(201326592);
                    }
                    if (Build.VERSION.SDK_INT >= 21) {
                        window.addFlags(Integer.MIN_VALUE);
                        window.setStatusBarColor(0);
                        window.setNavigationBarColor(0);
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "setImmersiveMode failed", t);
                }
            }
        });
    }

    @Override
    public void onActivityLifecycleChanged(Activity activity, int i) {
        super.onActivityLifecycleChanged(activity, i);
        try {
            if (i == 1 || i == 3) {
                this.mWindow = activity.getWindow();
            } else if (i == 6 && this.mWindow != null
                    && this.mWindow.hashCode() == activity.getWindow().hashCode()) {
                this.mWindow = null;
            }
            if (i == 3 || i == 1) {
                if (BuildFlag.STATUS_BAR_IMMERSIVE) {
                    setImmersiveMode(activity.getWindow());
                }
                setStatusBarDayNightMode(activity.getWindow(), this.mIsNightMode);
            }
        } catch (Throwable t) {
            Log.w(TAG, "onActivityLifecycleChanged failed", t);
        }
    }

    private void startISLService(Context context) {
        try {
            Intent intent = new Intent();
            intent.setClassName(context, "com.autonavi.auto.autostart.IntelligentSpeedLimitService");
            if (Build.VERSION.SDK_INT >= 26) {
                context.startForegroundService(intent);
            } else {
                context.startService(intent);
            }
        } catch (Throwable t) {
            Log.w(TAG, "startISLService failed", t);
        }
        try {
            if (this.mSpeedControl != null) {
                boolean isSpeedLimitEnabled = this.mSpeedControl.isSpeedLimitEnabled();
                Log.d(TAG, "ISpeed.isSpeedLimitEnabled=" + isSpeedLimitEnabled);
                AndroidDriveNavigation.nativeSetISLState(isSpeedLimitEnabled);
            }
        } catch (Throwable t) {
            Log.w(TAG, "nativeSetISLState(init) failed", t);
        }
    }

    @Override
    public void notifyISLElecInfo(double d, double d2, int i, int i2) {
        try {
            Log.d(TAG, "notifyISLElecInfo lon=" + d + " lat=" + d2 + " dist=" + i + " limit=" + i2);
            if (this.mSpeedControl != null) {
                this.mSpeedControl.setSpeedLimitingInfo(1073741826,
                        new SpeedLimit(new EleLimit(d, d2, i, i2), null, null));
            }
        } catch (Throwable t) {
            Log.w(TAG, "notifyISLElecInfo failed", t);
        }
    }

    @Override
    public void notifyISLJctWayInfo(double d, double d2, int i) {
        try {
            Log.d(TAG, "notifyISLJctWayInfo lon=" + d + " lat=" + d2 + " dist=" + i);
            if (this.mSpeedControl != null) {
                this.mSpeedControl.setSpeedLimitingInfo(1073741835,
                        new SpeedLimit(null, null, new JctWay(d, d2, i)));
            }
        } catch (Throwable t) {
            Log.w(TAG, "notifyISLJctWayInfo failed", t);
        }
    }

    @Override
    public void notifyISLRoadInfo(String str, int i) {
        try {
            Log.d(TAG, "notifyISLRoadInfo road=" + str + " class=" + i);
            if (this.mSpeedControl != null) {
                this.mSpeedControl.setSpeedLimitingInfo(1073741827,
                        new SpeedLimit(null, new RoadInfo(str, i), null));
            }
        } catch (Throwable t) {
            Log.w(TAG, "notifyISLRoadInfo failed", t);
        }
    }

    /* ---- 6.1 增量：电量/能源（ISensor 虚拟传感器） ---- */

    public PowerInfoData getPowerInfoByApi() {
        try {
            if (this.mSensor == null) {
                return null;
            }
            PowerInfoData powerInfoData = new PowerInfoData();
            float pct = this.mSensor.getSensorLatestValue(4210688 /* TYPE_EV_BATTERY_PERCENTAGE */);
            powerInfoData.setPercentOfResidualEnergy(pct);
            int state = this.mSensor.getSensorEvent(2102528 /* SENSOR_TYPE_EV_BATTERY_STATE */);
            powerInfoData.setCharging(state == 2102530 /* BATTERY_STATE_CHARGING */);
            Log.d(TAG, "getPowerInfoByApi pct=" + pct + " state=" + state);
            return powerInfoData;
        } catch (Throwable t) {
            Log.w(TAG, "getPowerInfoByApi failed", t);
            return null;
        }
    }

    @Override
    public PowerInfoData getPowertrainLoss() {
        return getPowerInfoByApi();
    }

    /* ---- ecarx id 落盘（app 私有目录，供 AndroidO 层复用） ---- */

    protected File getUidFile() {
        if (this.mContext == null) {
            return null;
        }
        File dir = new File(this.mContext.getFilesDir(), "dcy91");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return new File(dir, "uuid");
    }

    protected String readUidFile() {
        try {
            File f = getUidFile();
            if (f == null || !f.exists()) {
                return null;
            }
            FileInputStream fis = new FileInputStream(f);
            try {
                byte[] buf = new byte[(int) f.length()];
                int n = fis.read(buf);
                return n > 0 ? new String(buf, 0, n) : null;
            } finally {
                fis.close();
            }
        } catch (Throwable t) {
            Log.w(TAG, "readUidFile failed", t);
            return null;
        }
    }

    protected void writeUidFile(String uuid) {
        try {
            File f = getUidFile();
            if (f == null || uuid == null) {
                return;
            }
            FileOutputStream fos = new FileOutputStream(f);
            try {
                fos.write(uuid.getBytes());
            } finally {
                fos.close();
            }
        } catch (Throwable t) {
            Log.w(TAG, "writeUidFile failed", t);
        }
    }
}
