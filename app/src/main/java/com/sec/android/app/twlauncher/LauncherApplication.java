package com.sec.android.app.twlauncher;

import android.app.Application;

public class LauncherApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        try {
            Class<?> vmRuntimeClass = Class.forName("dalvik.system.VMRuntime");
            Object runtime = vmRuntimeClass.getMethod("getRuntime").invoke(null);
            vmRuntimeClass.getMethod("setMinimumHeapSize", long.class).invoke(runtime, 4194304L);
        } catch (Throwable t) {
            // Dalvik VMRuntime configuration for API 7
        }
    }
}
