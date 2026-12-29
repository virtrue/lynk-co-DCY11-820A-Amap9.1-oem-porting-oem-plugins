package com.autonavi.amapauto.location.model;

/* compile-only stubs of 9.1 location model classes. Field sets copied verbatim
   from src91 (verified identical to the 4.3-era shapes the port writes). */

public class LocDrPos implements Cloneable {
    public byte EW;
    public byte NS;
    public float alt;
    public float altAcc;
    public float course;
    public float courseAcc;
    public int dataType;
    public GPSDatetime dateTime;
    public float deltaAlt;
    public float deltaAltAcc;
    public int drType;
    public int gpsStatus;
    public float hdop;
    public int interval;
    public byte isEncrypted;
    public double moveDist;
    public int moveStatus;
    public float pdop;
    public float posAcc;
    public int rev;
    public int satNum;
    public float slopeAcc;
    public float slopeValue;
    public float speed;
    public float speedAcc;
    public float speedoMeter;
    public double stLat;
    public double stLon;
    public long tickTime;
    public LocViaductValid validField;
    public float vdop;
}
