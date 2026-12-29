package com.autonavi.amapauto.business.factory.preassemble.geely.bean;

import com.ecarx.xui.adaptapi.navigation.speed.ISpeedLimitingInfo;

/* verbatim port from 4.3 geely.bean.EleLimit */
public class EleLimit implements ISpeedLimitingInfo.ElecLimitingInfo {
    private int dist;
    private double latitude;
    private double longitude;
    private int speed;

    public EleLimit(double d, double d2, int i, int i2) {
        this.longitude = d;
        this.latitude = d2;
        this.dist = i;
        this.speed = i2;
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
        return this.dist;
    }

    @Override
    public int getSpeed() {
        return this.speed;
    }
}
