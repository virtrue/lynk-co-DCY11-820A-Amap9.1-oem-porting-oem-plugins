package com.ecarx.xui.adaptapi.navigation.speed;

public interface ISpeedCallback {
    void onSpeedDownReminder(int reason);

    void onSpeedLimitEnableChanged(boolean enable);

    void onTsrSpeedLimit(int value);
}
