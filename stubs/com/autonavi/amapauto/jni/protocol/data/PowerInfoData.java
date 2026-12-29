package com.autonavi.amapauto.jni.protocol.data;

/* compile-only stub of 9.1 PowerInfoData — public fields + setters used by the
   energy port. Real class in classes.dex. */
public class PowerInfoData {
    public double mPercentOfResidualEnergy;
    public boolean mIsCharging;

    public void setCharging(boolean z) {
        this.mIsCharging = z;
    }

    public void setPercentOfResidualEnergy(double d) {
        this.mPercentOfResidualEnergy = d;
    }
}
