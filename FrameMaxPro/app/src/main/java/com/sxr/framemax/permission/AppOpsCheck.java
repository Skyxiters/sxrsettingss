package com.sxr.framemax.permission;

import android.app.AppOpsManager;
import android.content.Context;
import android.os.Process;

public class AppOpsCheck {
    public static final int OP_USAGE_STATS = 43;
    public static boolean check(Context c, int op) {
        AppOpsManager m = (AppOpsManager) c.getSystemService(Context.APP_OPS_SERVICE);
        if (m == null) return false;
        try {
            String name = (String) AppOpsManager.class.getMethod("opToPublicName", int.class)
                    .invoke(null, op);
            int mode = m.checkOpNoThrow(name, Process.myUid(), c.getPackageName());
            return mode == AppOpsManager.MODE_ALLOWED;
        } catch (Exception e) {
            return false;
        }
    }
}
