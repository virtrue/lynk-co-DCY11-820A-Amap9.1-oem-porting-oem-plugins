package com.autonavi.amapauto.business.dr;

/* verbatim port from 4.3 com.autonavi.amapauto.business.dr.DrFrontFusionParam
   (field set; toString kept minimal since it is logging-only) */
public class DrFrontFusionParam {
    public float altAcc;
    public float courseAcc;
    public float deltaAlt;
    public float deltaAltAcc;
    public int drStatus;
    public String ew;
    public String gpsStatus;
    public float hdop;
    public boolean isDeltaAltAccValid;
    public boolean isDeltaAltValid;
    public boolean isMoveDistValid;
    public boolean isSlopeAccValid;
    public boolean isSlopeValueValid;
    public double moveDist;
    public int moveStatus;
    public String ns;
    public float pdop;
    public float posAcc;
    public int satnum;
    public float slopeAcc;
    public float slopeValue;
    public float speed;
    public float speedAcc;
    public long tickTime;

    @Override
    public String toString() {
        return "DrFrontFusionParam{tickTime=" + this.tickTime
                + ", speed=" + this.speed
                + ", drStatus=" + this.drStatus
                + ", moveStatus=" + this.moveStatus
                + ", satnum=" + this.satnum + "}";
    }
}
