package com.sxr.framemax.shizuku;
import com.sxr.framemax.IFrameMaxShell;

import android.os.Looper;

public class ShizukuUserServiceRunner {
    public static void serve(IFrameMaxShell service) {
        Looper.prepareMainLooper();
        ShizukuUserServiceHolder.set(service);
        Looper.loop();
    }
}
