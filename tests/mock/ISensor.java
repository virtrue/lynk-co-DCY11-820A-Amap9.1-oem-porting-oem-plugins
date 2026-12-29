package com.ecarx.xui.adaptapi.car.sensor;

import com.ecarx.xui.adaptapi.FunctionStatus;

/** Only the calls handled by the synthetic sensor in CheckAcc. */
public interface ISensor {
    int SENSOR_TYPE_IGNITION_STATE = 2097408;
    FunctionStatus isSensorSupported(int type);
    int getSensorEvent(int type);
    boolean registerListener(ISensorListener observer, int type);
    void unregisterListener(ISensorListener observer);

    interface ISensorListener {
        void onSensorEventChanged(int type, int state);
        void onSensorSupportChanged(int type, FunctionStatus status);
        void onSensorValueChanged(int type, float value);
    }
}
