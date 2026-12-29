package com.autonavi.amapauto.business.factory.preassemble.geely.bean;

import com.ecarx.xui.adaptapi.navigation.speed.ISpeedLimitingInfo;

/* verbatim port from 4.3 geely.bean.JctWay */
public class JctWay implements ISpeedLimitingInfo.JctWayInfo {
    private int distance;
    private double latitude;
    private double longitude;

    public JctWay(double d, double d2, int i) {
        this.longitude = d;
        this.latitude = d2;
        this.distance = i;
    }

    @Override
    public double getLong() {
        return this.longitude;
    }

    @Override
    public double getLat() {
        return this.latitude;
    }

    @Override
    public int getDist() {
        return this.distance;
    }
}
