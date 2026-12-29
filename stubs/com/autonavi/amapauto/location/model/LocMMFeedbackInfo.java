package com.autonavi.amapauto.location.model;

import java.util.List;

public class LocMMFeedbackInfo {
    public int count;
    public List<LocFeedbackNode> feedbackNodes;
    public boolean gpsOnRoad;
    public boolean hasMapData;
    public long ticktime;
    public double toRoadEndDist;
    public double toRoadStartDist;
}
