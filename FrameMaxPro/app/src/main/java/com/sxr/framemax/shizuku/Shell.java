package com.sxr.framemax.shizuku;

import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;

import com.sxr.framemax.util.SessionLog;

public class Shell {
    public interface Callback {
        void onResult(boolean ok, int code, String output);
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public static String[] execSync(String cmd) {
        try {
            String[] r = ShizukuManager.get().exec(cmd);
            boolean ok = r != null && r.length == 2 && "0".equals(r[0]);
            SessionLog.add(cmd, ok, r != null && r.length > 1 ? r[1] : "no service");
            return r;
        } catch (RemoteException e) {
            SessionLog.add(cmd, false, e.getMessage());
            return new String[]{"-1", e.getMessage()};
        }
    }

    public static void exec(String cmd, Callback cb) {
        new Thread(() -> {
            String[] r = execSync(cmd);
            boolean ok = r != null && r.length == 2 && "0".equals(r[0]);
            MAIN.post(() -> cb.onResult(ok, r == null ? -1 : Integer.parseInt(r[0]),
                    r == null ? "" : (r.length > 1 ? r[1] : "")));
        }).start();
    }

    public static boolean ok(String[] r) {
        return r != null && r.length == 2 && "0".equals(r[0]);
    }
}
