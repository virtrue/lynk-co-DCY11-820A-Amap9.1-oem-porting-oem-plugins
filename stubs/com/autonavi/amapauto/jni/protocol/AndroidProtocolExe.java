package com.autonavi.amapauto.jni.protocol;

/* compile-only stub of 9.1 AndroidProtocolExe — only the members the port calls.
   Real signatures verified in src91 (nativeAccOn / setHeadLampStatus /
   nativeRequestDayNightMode / setVehicleInfo all survive in 9.1). */
public class AndroidProtocolExe {
    public static native void nativeAccOn(int i, boolean z);

    public static native void setHeadLampStatus(int i, int i2);

    public static native void nativeRequestDayNightMode(int i);

    public static native void setVehicleInfo(String str, String str2, String str3, String str4,
                                              double d, double d2, int i, int i2);
}
