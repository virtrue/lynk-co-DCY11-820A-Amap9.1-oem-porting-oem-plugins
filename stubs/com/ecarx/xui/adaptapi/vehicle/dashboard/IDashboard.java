package com.ecarx.xui.adaptapi.vehicle.dashboard;

/* xui-flavor IDashboard — distinct from com.ecarx.sdk.vehicle.dashboard.IDashboard.
   The 4.3 Gkui base registers the ACC observer through THIS one
   (Vehicle.create(...).getDashboard()), while JILI_AndroidO registers the
   DashboardHint observer through the sdk VehicleAPI one. Both paths are kept. */

public interface IDashboard {
    boolean attachVehicleACCStatusObserver(IVehicleACCStatusObserver observer);

    void detachVehicleACCStatusObserver(IVehicleACCStatusObserver observer);

    interface IVehicleACCStatusObserver {
        void onVehicleACCStatusChanged(int status);
    }
}
