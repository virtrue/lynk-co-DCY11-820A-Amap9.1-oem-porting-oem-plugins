package com.autonavi.amapauto.app;

import android.app.Application;

/* compile-only stub of 9.1 MapApplicationProxy (manifest application entry).
   At runtime the REAL proxy runs; its superclass was patched to the killer
   (bin.mt.signature.KillerApplication) by the coexistence build. Our
   DcyApplicationProxy extends the real class; only lifecycle passthrough is
   needed for compilation. */
public class MapApplicationProxy extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
    }
}
