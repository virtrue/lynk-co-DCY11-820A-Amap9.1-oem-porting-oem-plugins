package com.autonavi.amapauto.business.factory.preassemble.geely.bean;

import com.ecarx.xui.adaptapi.navigation.speed.ISpeedLimitingInfo;

/* verbatim port from 4.3 geely.bean.SpeedLimit */
public class SpeedLimit implements ISpeedLimitingInfo {
    private ISpeedLimitingInfo.ElecLimitingInfo elecLimitingInfo;
    private ISpeedLimitingInfo.JctWayInfo jctWayInfo;
    private ISpeedLimitingInfo.RoadInfo roadInfo;

    public SpeedLimit(ISpeedLimitingInfo.ElecLimitingInfo elecLimitingInfo,
                      ISpeedLimitingInfo.RoadInfo roadInfo,
                      ISpeedLimitingInfo.JctWayInfo jctWayInfo) {
        this.elecLimitingInfo = elecLimitingInfo;
        this.roadInfo = roadInfo;
        this.jctWayInfo = jctWayInfo;
    }

    @Override
    public ISpeedLimitingInfo.ElecLimitingInfo getElecLimitingInfo() {
        return this.elecLimitingInfo;
    }

    @Override
    public ISpeedLimitingInfo.RoadInfo getRoadInfo() {
        return this.roadInfo;
    }

    @Override
    public ISpeedLimitingInfo.JctWayInfo getJctWayInfo() {
        return this.jctWayInfo;
    }
}
