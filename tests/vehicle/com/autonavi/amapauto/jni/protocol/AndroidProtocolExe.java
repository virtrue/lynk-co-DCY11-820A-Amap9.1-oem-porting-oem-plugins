package com.autonavi.amapauto.jni.protocol;

/** JVM test double only: record the arguments crossing the Java boundary. */
public final class AndroidProtocolExe {
    public static final StringBuilder calls = new StringBuilder();
    public static boolean fail;
    public static void nativeAccOn(int requestId, boolean on) {
        if (requestId != 0) throw new AssertionError("requestId");
        calls.append(on ? '1' : '0');
        if (fail) throw new UnsatisfiedLinkError("simulated");
    }
}
