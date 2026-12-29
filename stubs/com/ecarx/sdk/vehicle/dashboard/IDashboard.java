package com.ecarx.sdk.vehicle.dashboard;

public interface IDashboard {
    boolean attachDashboardHintChangeObserver(IDashboardHintObserver observer);

    void detachDashboardHintChangeObserver(IDashboardHintObserver observer);

    void attachVehicleACCStatusObserver(IVehicleACCStatusObserver observer);

    void detachVehicleACCStatusObserver(IVehicleACCStatusObserver observer);

    interface IDashboardHintObserver {
        void onDashboardHintChanged(int hintId, int status);
    }

    interface IVehicleACCStatusObserver {
        void onVehicleACCStatusChanged(int status);
    }
}
