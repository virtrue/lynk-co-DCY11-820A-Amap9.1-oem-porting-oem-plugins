package com.ecarx.sdk.device;

import android.content.Context;
import com.ecarx.sdk.device.daynightmode.IDayNightMode;
import com.ecarx.sdk.openapi.ECarXApiClient;

public class DeviceAPI {
    public static DeviceAPI get(Context context) { throw new RuntimeException("stub"); }

    public static DeviceAPI createDeviceAPI(Context context) { throw new RuntimeException("stub"); }

    public void init(Context context, ECarXApiClient.Callback callback) { }

    public String getXDSN() { throw new RuntimeException("stub"); }

    public String getSupplierCode() { throw new RuntimeException("stub"); }

    public IDayNightMode getDayNightMode() { throw new RuntimeException("stub"); }

    public void attachEcarxIdWatcher(IEcarxIdWatcher watcher) { }

    public void dettachEcarxIdWatcher() { }
}
