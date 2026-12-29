package com.ecarx.xui.adaptapi.vehicle.sensor;

public interface ISensor {
    float getSensorLatestValue(int sensorType);

    int getSensorEvent(int sensorType);
}
