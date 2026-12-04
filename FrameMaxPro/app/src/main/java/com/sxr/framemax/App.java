package com.sxr.framemax;

import android.app.Application;

import com.sxr.framemax.shizuku.ShizukuManager;
import com.sxr.framemax.util.Prefs;
import com.sxr.framemax.util.SessionLog;

public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            try {
                java.io.StringWriter sw = new java.io.StringWriter();
                e.printStackTrace(new java.io.PrintWriter(sw));
                String s = sw.toString();
                if (s.length() > 3000) s = s.substring(0, 3000);
                Prefs.put("last_crash", System.currentTimeMillis() + "\n" + s);
            } catch (Throwable ignored) { }
            if (prev != null) prev.uncaughtException(t, e);
        });
        try {
            Prefs.init(this);
            SessionLog.init(this);
            ShizukuManager.get().init();
        } catch (Throwable t) {
            Prefs.put("last_crash", "App.onCreate: " + t);
        }
    }
}
