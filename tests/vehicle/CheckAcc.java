import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;
import com.ecarx.xui.adaptapi.FunctionStatus;
import com.ecarx.xui.adaptapi.car.Car;
import com.ecarx.xui.adaptapi.car.ICar;
import com.ecarx.xui.adaptapi.car.sensor.ISensor;
import com.ecarx.xui.adaptapi.car.sensor.ISensor.ISensorListener;
import java.lang.reflect.Proxy;

/** Deterministic fake looper. The public tests use the interfaces in tests/mock. */
public class CheckAcc {
    static final int TYPE = 2097408, UNK = 2097409, OFF = 2097411, START = 2097414, DRIVE = 2097415;
    static final Context APP = new Context();
    static final Object A = new Object(), B = new Object();
    static int queries, attached, detached, checks, value = UNK;
    static ISensorListener listener;
    static String mode = "";
    static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError(name + ": " + Log.lines);
        System.out.println("PASS " + name);
        checks++;
    }
    static long count(String token) {
        return Log.lines.stream().filter(s -> s.contains(token)).count();
    }
    static Object sensorCall(String method, Object[] args) {
        if (method.equals("unregisterListener")) {
            if (listener != args[0]) throw new AssertionError("wrong instance");
            detached++;
            listener = null;
            if (mode.equals("unregError")) throw new IllegalStateException();
            return null;
        }
        if (!args[args.length-1].equals(TYPE)) throw new AssertionError("wrong sensor");
        switch (method) {
            case "isSensorSupported": return value == UNK ? FunctionStatus.notavailable : FunctionStatus.active;
            case "getSensorEvent":
                if (mode.equals("missing")) throw new NoSuchMethodError();
                queries++;
                return value;
            case "registerListener":
                if (listener != null) throw new AssertionError("overlap");
                attached++;
                listener = (ISensorListener)args[0];
                if (mode.equals("denied")) throw new SecurityException();
                if (mode.equals("stopInside")) AccObserve.stop(A);
                if (!mode.equals("silent")) listener.onSensorEventChanged(TYPE, value);
                return !mode.equals("reject");
            default: throw new AssertionError(method);
        }
    }
    public static void main(String[] args) {
        ClassLoader cl = CheckAcc.class.getClassLoader();
        ISensor sensor = (ISensor)Proxy.newProxyInstance(cl,new Class<?>[]{ISensor.class},
                (obj,m,a) -> sensorCall(m.getName(),a));
        ICar car = (ICar)Proxy.newProxyInstance(cl,new Class<?>[]{ICar.class},
                (obj,m,a) -> mode.equals("nullSensor") ? null : sensor);
        Build.DEVICE = "other";
        AccObserve.start(A,APP);
        check(HandlerThread.open == 0,"device gate");
        Build.DEVICE = "dcy11";
        APP.permission = -1;
        AccObserve.start(A,APP);
        check(HandlerThread.open == 0 && count("permission denied")==1,"permission gate");
        APP.permission = 0;
        AccObserve.start(A,APP);
        Handler.drain();
        check(count("NULL_CAR")==1 && HandlerThread.open==0,"missing car");
        Car.factory = car;
        mode = "nullSensor";
        AccObserve.start(A,APP);
        Handler.drain();
        check(count("NO_SENSOR")==1 && HandlerThread.open==0,"missing sensor");
        mode = "";
        AccObserve.start(A,APP);
        Handler.jobs.remove().run();
        check(queries==1 && attached==0 && Handler.jobs.size()==1,"undefined warmup");
        value = DRIVE;
        Handler.drain();
        AccObserve.start(A,APP);
        Handler.drain();
        check(attached==1 && count("earlyEvents=1")==1 && count("kind=snapshot")==1,
                "synchronous snapshot and repeated start");
        ISensorListener old = listener;
        old.onSensorEventChanged(TYPE+1,OFF);
        old.onSensorEventChanged(TYPE,DRIVE);
        old.onSensorEventChanged(TYPE,OFF);
        old.onSensorEventChanged(TYPE,OFF);
        old.onSensorEventChanged(TYPE,DRIVE);
        check(count("kind=change")==2 && count("kind=duplicate")==2 && count("EVENT n=")==5,
                "real probe sequence plus duplicates and unrelated event");
        old.onSensorEventChanged(TYPE,UNK);
        old.onSensorEventChanged(TYPE,START);
        old.onSensorSupportChanged(TYPE, FunctionStatus.notavailable);
        old.onSensorEventChanged(TYPE,DRIVE);
        old.onSensorValueChanged(TYPE,1f);
        check(count("kind=change")==2 && count("kind=snapshot")==3 && count("FLOAT ignored")==1,
                "undefined and support loss rebaseline");
        AccObserve.start(B,APP);
        AccObserve.stop(A);
        Handler.drain();
        int size = Log.lines.size();
        old.onSensorEventChanged(TYPE,OFF);
        check(listener!=old && listener!=null && detached==1 && size==Log.lines.size(),"replacement and stale callback");
        AccObserve.stop(B);
        AccObserve.stop(B);
        Handler.drain();
        check(detached==2 && HandlerThread.open==0,"exactly one detach per generation");
        for (String scenario : new String[]{"reject","denied","missing","stopInside","unregError","silent"}) {
            mode = scenario;
            Log.lines.clear();
            AccObserve.start(A,APP);
            Handler.drain();
            if (scenario.equals("silent")) {
                listener.onSensorEventChanged(TYPE,OFF);
                check(count("kind=change")==1 && count("earlyEvents=0")==1,"query without instant callback");
            } else if (!scenario.equals("unregError")) {
                check(HandlerThread.open==0 && listener==null,"automatic stop "+scenario);
            }
            AccObserve.stop(A);
            Handler.drain();
            check(HandlerThread.open==0 && listener==null && attached==detached,"cleanup "+scenario);
        }
        mode = "";
        value = UNK;
        queries = 0;
        AccObserve.start(A,APP);
        Handler.drain();
        check(queries==41 && count("TIMEOUT")==1 && HandlerThread.open==0,"bounded readiness");
        AccObserve.start(A,APP);
        Handler.jobs.remove().run();
        AccObserve.stop(A);
        AccObserve.start(B,APP);
        AccObserve.stop(B);
        Handler.drain();
        check(queries==42 && HandlerThread.open==0,"cancel retry and rapid teardown");
        System.out.println("TOTAL "+checks);
    }
}
