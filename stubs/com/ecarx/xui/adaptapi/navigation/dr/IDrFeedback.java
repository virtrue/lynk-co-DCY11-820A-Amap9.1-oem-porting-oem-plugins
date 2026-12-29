package com.ecarx.xui.adaptapi.navigation.dr;

public interface IDrFeedback {
    int getCount();

    long getTicktime();

    double toRoadStartDist();

    double toRoadEndDist();

    LocFeedbackNode[] getFeedbackNode();

    interface LocFeedbackNode {
        int getLon();

        int getLat();

        int getZLevel();

        float getRoadAZi();

        float getProbability();

        int getFeedbackType();

        int getRoadWidth();
    }
}
