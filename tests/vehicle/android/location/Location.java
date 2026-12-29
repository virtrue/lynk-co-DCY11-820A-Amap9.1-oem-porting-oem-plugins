package android.location;
public class Location {
    public String provider = "gps";
    public boolean mock;
    public boolean has = true;
    public float speed;
    public long sample;
    public boolean hasSpeed() { return has; }
    public float getSpeed() { return speed; }
    public String getProvider() { return provider; }
    public long getElapsedRealtimeNanos() { return sample * 1000000L; }
    public boolean isFromMockProvider() { return mock; }
}
