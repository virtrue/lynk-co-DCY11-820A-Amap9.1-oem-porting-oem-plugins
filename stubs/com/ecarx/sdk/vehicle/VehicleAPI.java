package com.ecarx.sdk.vehicle;

import android.content.Context;
import com.ecarx.sdk.openapi.ECarXApiClient;
import com.ecarx.sdk.vehicle.carinfo.ICarInfo;
import com.ecarx.sdk.vehicle.dashboard.IDashboard;

public class VehicleAPI {
    public static VehicleAPI get(Context context) { throw new RuntimeException("stub"); }

    public void init(Context context, ECarXApiClient.Callback callback) { }

    public ICarInfo getCarInfo() { throw new RuntimeException("stub"); }

    public IDashboard getDashboard() { throw new RuntimeException("stub"); }
}
