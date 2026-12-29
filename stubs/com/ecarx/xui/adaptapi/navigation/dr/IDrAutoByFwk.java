package com.ecarx.xui.adaptapi.navigation.dr;

public interface IDrAutoByFwk {
    void registerListener(IDrPosListener listener);

    void unregisterListener(IDrPosListener listener);

    void updateFeedback(IDrPos pos, IDrFeedback feedback);

    interface IDrPosListener {
        void onDrPosChanged(IDrPos pos);
    }

    interface IDrPos {
        long getTicktime();

        float getSpeed();

        String getNS();

        String getEW();

        int getSatNum();

        float getHdop();

        String getGPSStatus();

        float getPosAcc();

        float getCourseAcc();

        float getSpeedAcc();

        int getDRStatus();

        int getMoveStatus();

        boolean isDeltaAltValid();

        float getDeltaAlt();

        boolean isDeltaAltAccValid();

        float getDeltaAltAcc();

        boolean isSlopeValueValid();

        float getSlopeValue();

        boolean isSlopeAccValid();

        float getSlopeAcc();

        boolean isMoveDistValid();

        double getMoveDist();
    }
}
