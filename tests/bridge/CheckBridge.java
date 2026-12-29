import android.location.Location;
import android.os.SystemClock;

/** Host-only stand-in for the two native arguments. Never packaged. */
public class CheckBridge {
    static int count, seconds, packed, result;
    static int capture(int s, int p) {
        count++;
        seconds = s;
        packed = p;
        return result;
    }
    static void expect(Location l, long time, int n, int speed, String label) {
        DcySpeed.accept(l);
        if (count != n || seconds * 1000L + (packed >>> 10) != time || (packed & 1023) != speed+2)
            throw new AssertionError(label + " n=" + count + " s=" + seconds + " data=" + packed);
        System.out.println("PASS " + label);
    }
    public static void main(String[] args) {
        Location l = new Location();
        long now = SystemClock.now = 8912812682L;
        l.speed = 5.5f;
        l.sample = now-2499;
        expect(l,l.sample,1,19,"long uptime, sample time, truncate");
        l.speed = 0;
        expect(l,l.sample,1,19,"duplicate cannot change speed");
        l.sample--;
        expect(l,now-2499,1,19,"out of order cannot overwrite");
        l.sample = now-15;
        expect(l,l.sample,2,0,"true stop");
        l.sample = now+5;
        expect(l,now,3,-1,"future invalidates without pinning newest");
        l.sample = now-10;
        l.mock = true;
        expect(l,l.sample,4,-1,"mock rejected");
        l.mock = false;
        l.sample++;
        l.speed = 12.5f;
        result = -1;
        expect(l,l.sample,5,45,"failed clock lookup");
        result = 0;
        expect(l,l.sample,6,45,"unpublished sample retry");
        SystemClock.now += 10000;
        l.sample = now;
        expect(l,l.sample,7,-1,"expired fix");
        l.sample = 0;
        expect(l,SystemClock.now,8,-1,"missing timestamp only clears");
        l.sample = SystemClock.now;
        expect(l,l.sample,9,45,"fresh data resumes");
    }
}
