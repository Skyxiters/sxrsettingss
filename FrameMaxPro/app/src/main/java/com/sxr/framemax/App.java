package com.sxr.framemax;

import android.app.Application;

import com.sxr.framemax.shizuku.ShizukuManager;
import com.sxr.framemax.util.Prefs;
import com.sxr.framemax.util.SessionLog;


public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        Prefs.init(this);
        SessionLog.init(this);
        ShizukuManager.get().init();
    }
}
