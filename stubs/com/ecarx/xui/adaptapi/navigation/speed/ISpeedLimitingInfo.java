package com.ecarx.xui.adaptapi.navigation.speed;

public interface ISpeedLimitingInfo {
    ElecLimitingInfo getElecLimitingInfo();

    RoadInfo getRoadInfo();

    JctWayInfo getJctWayInfo();

    interface ElecLimitingInfo {
        double getLong();

        double getLat();

        int getDist();

        int getSpeed();
    }

    interface RoadInfo {
        String getRoadName();

        int getRoadClass();
    }

    interface JctWayInfo {
        double getLong();

        double getLat();

        int getDist();
    }
}
