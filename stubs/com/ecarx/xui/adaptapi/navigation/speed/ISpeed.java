package com.ecarx.xui.adaptapi.navigation.speed;

public interface ISpeed {
    void registerSpeedCallback(ISpeedCallback callback);

    void unregisterSpeedCallback(ISpeedCallback callback);

    void setSpeedLimitingInfo(int infoId, ISpeedLimitingInfo info);

    boolean isSpeedLimitEnabled();
}
