package com.autonavi.amapauto.app;

import android.app.Application;
import android.content.Context;
import android.util.Log;

/**
 * DCY11 通道链 9.1 移植 · 应用入口钩子。
 *
 * manifest 的 application@name 由 MapApplicationProxy 等长替换为本类
 * （com.autonavi.amapauto.app.DcyApplicationProxy，45 字符等长，string-pool 偏移不变）。
 *
 * 本类不改变任何既有生命周期行为：attachBaseContext/onCreate 全部透传给真实
 * MapApplicationProxy（其父类是被共存补丁替换过的 killer）。仅在主进程
 * Application.onCreate 尾部启动通道注入轮询器。
 *
 * 注入器 Dcy91Injector 与通道链位于默认包（宿主 9.1 的混淆类 tj/uo/cp 均为
 * 默认包，命名包源码无法引用默认包类），故经反射调用。
 */
public class DcyApplicationProxy extends MapApplicationProxy {
    private static final String TAG = "Dcy91Proxy";
    private static final String INJECTOR_CLASS = "Dcy91Injector";

    @Override
    public void onCreate() {
        super.onCreate();
        try {
            if (isMainProcess(this)) {
                Class<?> injector = Class.forName(INJECTOR_CLASS);
                injector.getMethod("start", Context.class).invoke(null, this);
                Log.i(TAG, "DCY91 injector started");
            } else {
                Log.d(TAG, "skip inject in process " + getProcessNameCompat(this));
            }
        } catch (Throwable t) {
            Log.e(TAG, "onCreate hook failed", t);
        }
    }

    private static boolean isMainProcess(Context context) {
        String pkg = context.getPackageName();
        String proc = getProcessNameCompat(context);
        return pkg == null || pkg.equals(proc);
    }

    private static String getProcessNameCompat(Context context) {
        try {
            Object name = Application.class.getMethod("getProcessName").invoke(null);
            if (name instanceof String) {
                return (String) name;
            }
        } catch (Throwable ignored) {
        }
        try {
            int pid = android.os.Process.myPid();
            android.app.ActivityManager am = (android.app.ActivityManager)
                    context.getSystemService(Context.ACTIVITY_SERVICE);
            if (am != null) {
                for (android.app.ActivityManager.RunningAppProcessInfo p : am.getRunningAppProcesses()) {
                    if (p.pid == pid) {
                        return p.processName;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return context.getPackageName();
    }
}
