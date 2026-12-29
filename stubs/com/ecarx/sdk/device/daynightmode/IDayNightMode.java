package com.ecarx.sdk.device.daynightmode;

public interface IDayNightMode {
    boolean registerDayNightModeCallBack(IDayNightChangeCallBack callBack);

    boolean unregisterDayNigntModeCallBack(IDayNightChangeCallBack callBack);

    int getDayNight();

    interface IDayNightChangeCallBack {
        void onDayNightModeChange(int i);

        void onDayNightChanged(int i);
    }
}
