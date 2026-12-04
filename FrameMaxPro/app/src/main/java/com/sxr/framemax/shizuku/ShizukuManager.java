package com.sxr.framemax.shizuku;
import com.sxr.framemax.IFrameMaxShell;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import rikka.shizuku.Shizuku;

public class ShizukuManager {
    private static final ShizukuManager INSTANCE = new ShizukuManager();
    public static ShizukuManager get() { return INSTANCE; }

    private static final String SERVICE_ID = "framemax_shell";
    private static final String SERVICE_CLASS = "com.sxr.framemax.shizuku.ShellService";
    private static final String SERVICE_VERSION = "2";

    private volatile long readyAt = 0L;
    private volatile int servicePid = -1;
    private volatile int serviceUid = -1;

    public long readyAt() { return readyAt; }
    public int servicePid() { return servicePid; }
    public int serviceUid() { return serviceUid; }

    private volatile IFrameMaxShell service;
    private volatile boolean binderReceived = false;
    private Runnable onReady;

    public void init() {
        Shizuku.addBinderReceivedListenerSticky(new Shizuku.OnBinderReceivedListener() {
            @Override
            public void onBinderReceived() {
                binderReceived = true;
                bindService();
                if (onReady != null) onReady.run();
            }
        });
    }

    public boolean installed() { return binderReceived || Shizuku.pingBinder(); }
    public boolean granted() {
        try { return installed() && Shizuku.checkSelfPermission() == 0; }
        catch (Exception e) { return false; }
    }
    public boolean ready() { return granted() && service != null; }

    public void request(Runnable onResult) {
        this.onReady = onResult;
        if (!installed()) return;
        if (granted()) { bindService(); onResult.run(); return; }
        Shizuku.requestPermission(0);
    }

    public void onPermissionResult(boolean ok) {
        if (ok) bindService();
        if (onReady != null) onReady.run();
    }

    private void bindService() {
        if (!granted() || service != null) return;
        try {
            Shizuku.UserServiceArgs args = new Shizuku.UserServiceArgs(
                    new ComponentName("com.sxr.framemax", SERVICE_CLASS))
                    .version(Integer.parseInt(SERVICE_VERSION))
                    .processNameSuffix(SERVICE_ID)
                    .debuggable(false);
            Shizuku.bindUserService(args, new ServiceConnection() {
                @Override public void onServiceConnected(ComponentName n, IBinder b) {
                    service = IFrameMaxShell.Stub.asInterface(b);
                    readyAt = android.os.SystemClock.elapsedRealtime();
                    try {
                        servicePid = service.getPid();
                        serviceUid = service.getUid();
                    } catch (Exception ignored) { }
                }
                @Override public void onServiceDisconnected(ComponentName n) {
                    service = null;
                    readyAt = 0L;
                    servicePid = -1;
                    serviceUid = -1;
                }
            });
        } catch (Exception ignored) { }
    }

    public IFrameMaxShell shell() { return service; }

    public String[] exec(String cmd) throws RemoteException {
        IFrameMaxShell s = service;
        if (s == null) throw new RemoteException("UserService not connected");
        return s.exec(cmd);
    }
}
