package com.ecarx.sdk.openapi;

/* ECARX SDK compile-only stubs. The SDK lives in the car's system classpath at
   runtime; these stubs exist only for javac and are NOT packed into the APK.
   Shapes copied from how the 4.3/6.1 Geely channel chain uses them (that chain
   ran against the real SDK on this very head unit). */

public class ECarXApiClient {
    public interface Callback {
        void onAPIReady(boolean z);
    }
}
