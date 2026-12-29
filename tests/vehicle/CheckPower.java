import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;
import com.ecarx.xui.adaptapi.FunctionStatus;
import com.ecarx.xui.adaptapi.car.Car;
import com.ecarx.xui.adaptapi.car.ICar;
import com.ecarx.xui.adaptapi.car.sensor.ISensor;
import com.ecarx.xui.adaptapi.car.sensor.ISensor.ISensorListener;
import com.autonavi.amapauto.jni.protocol.AndroidProtocolExe;
import java.lang.reflect.Proxy;

public class CheckPower extends CheckAcc {
    static StringBuilder calls = AndroidProtocolExe.calls;
    static int snapshot;
    static void open(int initial, int immediate) {
        value = initial;
        snapshot = immediate;
        calls.setLength(0);
        Log.lines.clear();
        AccObserve.start(A,APP);
        Handler.drain();
        if (calls.length()!=0) throw new AssertionError("snapshot notification");
    }
    static void send(int... values) {
        for (int v: values) listener.onSensorEventChanged(TYPE,v);
    }
    static void expect(String expected,String test) {
        Handler.drain();
        check(expected.equals(calls.toString()),test+" calls="+calls);
    }
    static void close() {
        AccObserve.stop(A);
        Handler.drain();
        if (listener!=null || HandlerThread.open!=0) throw new AssertionError("cleanup");
        mode = "";
    }
    static void scenario(String test,int initial,String expected,int... values) {
        open(initial,initial);
        send(values);
        expect(expected,test);
        close();
    }
    public static void main(String[] args) {
        ClassLoader cl = CheckPower.class.getClassLoader();
        ISensor sensor = (ISensor)Proxy.newProxyInstance(cl,new Class<?>[]{ISensor.class},(obj,m,a) -> {
            if (m.getName().equals("registerListener")) {
                String saved = mode;
                mode = "silent";
                sensorCall(m.getName(),a);
                mode = saved;
                if (snapshot!=0) listener.onSensorEventChanged(TYPE,snapshot);
                return !mode.equals("reject");
            }
            return sensorCall(m.getName(),a);
        });
        Car.factory = (ICar)Proxy.newProxyInstance(cl,new Class<?>[]{ICar.class},(obj,m,a) -> sensor);
        Build.DEVICE = "other";
        check(!AccPower.direct(),"legacy allowed elsewhere");
        Build.DEVICE = "dcy11";
        check(AccPower.direct(),"DCY11 single source");
        open(Integer.parseInt(args[0]),Integer.parseInt(args[0]));
        expect("","initial registration");
        send(Integer.parseInt(args[1]));
        check(calls.length()==0,"no JNI on sensor callback stack");
        expect("0","live OFF");
        send(Integer.parseInt(args[2]));
        expect("01","DRIVING after OFF");
        check(count("CALL gen=")==2 && count("RETURN gen=")==2,"paired logs");
        close();
        scenario("OFF first is snapshot",OFF,"",OFF,DRIVE,START);
        scenario("OFF first then complete cycle",OFF,"01",START,DRIVE,OFF,DRIVE);
        scenario("duplicate OFF and DRIVING",DRIVE,"01",OFF,OFF,DRIVE,DRIVE);
        scenario("START to DRIVING",DRIVE,"01",OFF,START,DRIVE);
        scenario("DRIVING to START",START,"01",OFF,DRIVE,START);
        scenario("no OFF",DRIVE,"",START,DRIVE,DRIVE,START);
        scenario("two full cycles queued",DRIVE,"0101",OFF,START,DRIVE,OFF,DRIVE);
        scenario("undefined cannot generate OFF",DRIVE,"",UNK,OFF,DRIVE);
        scenario("undefined does not lose a pending ON",DRIVE,"01",OFF,UNK,DRIVE);
        scenario("unmapped values never notify",DRIVE,"",2097410,2097412,2097413,42);
        scenario("convenience during cycle",DRIVE,"01",2097413,OFF,2097413,DRIVE);
        open(DRIVE,OFF);
        send(OFF,START);
        expect("","snapshot differing from query");
        close();
        open(DRIVE,0);
        send(OFF,DRIVE);
        expect("01","no instant callback");
        close();
        open(DRIVE,DRIVE);
        listener.onSensorEventChanged(TYPE+1,OFF);
        listener.onSensorValueChanged(TYPE,OFF);
        listener.onSensorSupportChanged(TYPE,FunctionStatus.notavailable);
        send(DRIVE,OFF);
        listener.onSensorSupportChanged(TYPE,FunctionStatus.active);
        send(OFF,DRIVE);
        expect("","unrelated, float, support gap");
        send(OFF);
        listener.onSensorSupportChanged(TYPE,FunctionStatus.error);
        send(START);
        expect("0","inactive cannot wake");
        listener.onSensorSupportChanged(TYPE,FunctionStatus.active);
        send(DRIVE,START);
        expect("01","resume a pending pair");
        close();
        mode="reject";
        open(DRIVE,OFF);
        check(listener==null && calls.length()==0,"rejected registration");
        close();
        open(DRIVE,DRIVE);
        ISensorListener stale = listener;
        send(OFF);
        AccObserve.stop(A);
        AccObserve.start(A,APP);
        Handler.drain();
        stale.onSensorEventChanged(TYPE,START);
        send(DRIVE);
        expect("","stale queued and stale listener");
        send(OFF,DRIVE);
        expect("01","replacement generation");
        close();
        open(DRIVE,DRIVE);
        AndroidProtocolExe.fail=true;
        send(OFF,OFF);
        expect("0","missing JNI contained without retry");
        AndroidProtocolExe.fail=false;
        send(START,DRIVE);
        expect("01","release after failed call");
        check(count("FAIL gen=")==1 && count("RETURN gen=")==1,"distinguish failure and return");
        close();
        System.out.println("TOTAL "+checks);
    }
}
