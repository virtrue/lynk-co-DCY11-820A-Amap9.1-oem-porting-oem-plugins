package com.autonavi.amapauto.business.factory.preassemble.geely.bean;

import com.ecarx.xui.adaptapi.navigation.speed.ISpeedLimitingInfo;

/* verbatim port from 4.3 geely.bean.RoadInfo */
public class RoadInfo implements ISpeedLimitingInfo.RoadInfo {
    private int roadClass;
    private String roadName;

    public RoadInfo(String str, int i) {
        this.roadName = str;
        this.roadClass = i;
    }

    @Override
    public String getRoadName() {
        return this.roadName;
    }

    @Override
    public int getRoadClass() {
        return this.roadClass;
    }
}
