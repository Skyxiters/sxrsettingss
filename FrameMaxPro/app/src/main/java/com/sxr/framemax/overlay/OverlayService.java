package com.sxr.framemax.overlay;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

import com.sxr.framemax.R;
import com.sxr.framemax.core.FpsReader;
import com.sxr.framemax.core.Metrics;
import com.sxr.framemax.shizuku.Shell;
import com.sxr.framemax.util.Prefs;

import java.util.ArrayList;
import java.util.List;

public class OverlayService extends Service {
    private static volatile boolean running = false;

    private WindowManager wm;
    private HudView hud;
    private Handler handler;
    private Runnable sampler;
    private float lastX, lastY;
    private long lastBoost = 0;

    public static boolean isRunning() { return running; }

    public static void start(Context c) {
        c.startForegroundService(new Intent(c, OverlayService.class));
    }

    public static void stop(Context c) {
        c.stopService(new Intent(c, OverlayService.class));
    }

    @Override
    public IBinder onBind(Intent i) { return null; }

    @Override
    public void onCreate() {
        super.onCreate();
        running = true;
        String chId = "framemax_overlay";
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        nm.createNotificationChannel(new NotificationChannel(chId, "Overlay",
                NotificationManager.IMPORTANCE_LOW));
        Notification n = new Notification.Builder(this, chId)
                .setContentTitle("FrameMax Pro")
                .setContentText("Monitoring Active")
                .setSmallIcon(android.R.drawable.stat_notify_sync)
                .build();
        if (android.os.Build.VERSION.SDK_INT >= 34) {
            startForeground(1, n, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(1, n);
        }

        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        hud = new HudView(this);
        applyStyle();
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.x = 40; lp.y = 120;
        wm.addView(hud, lp);

        hud.setOnTouchListener((v, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    lastX = e.getRawX(); lastY = e.getRawY();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    lp.x += (int) (e.getRawX() - lastX);
                    lp.y += (int) (e.getRawY() - lastY);
                    lastX = e.getRawX(); lastY = e.getRawY();
                    try { wm.updateViewLayout(hud, lp); } catch (Exception ignored) { }
                    return true;
            }
            return false;
        });

        handler = new Handler(Looper.getMainLooper());
        sampler = new Runnable() {
            @Override public void run() {
                new Thread(() -> {
                    float fps = FpsReader.read();
                    float temp = Metrics.batteryTemp(OverlayService.this);
                    float cpu = Metrics.cpuUsage();
                    float ram = Metrics.ramPct(OverlayService.this);
                    maybeBoost();
                    handler.post(() -> {
                        if (hud == null) return;
                        hud.update(fps <= 0 ? "--" : String.valueOf(Math.round(fps)),
                                String.format("%.0f", temp),
                                String.valueOf(Math.round(cpu)),
                                String.format("%.0f%%", ram));
                    });
                    handler.postDelayed(this, 1200);
                }).start();
            }
        };
        sampler.run();
    }

    private void applyStyle() {
        int alpha = Prefs.integer("hud_alpha", 160);
        int bgIdx = Prefs.integer("hud_bg", 0);
        int[] bgs = {Color.BLACK, 0xFF0A1128, 0xFF1A1A1A, Color.TRANSPARENT};
        hud.refreshStyle(bgs[bgIdx], alpha,
                Prefs.integer("hud_border_color", 0xFFE50914), Prefs.integer("hud_border_w", 2));
    }

    private void maybeBoost() {
        if (!Prefs.bool("boost_on_launch", false)) return;
        if (System.currentTimeMillis() - lastBoost < 30_000) return;
        if (!Permissions2.hasUsage(this)) return;
        try {
            android.app.usage.UsageStatsManager usm = (android.app.usage.UsageStatsManager)
                    getSystemService(Context.USAGE_STATS_SERVICE);
            long now = System.currentTimeMillis();
            List<android.app.usage.UsageEvents.Event> events = new ArrayList<>();
            android.app.usage.UsageEvents ev = usm.queryEvents(now - 8000, now);
            android.app.usage.UsageEvents.Event e = new android.app.usage.UsageEvents.Event();
            String top = null;
            while (ev.hasNextEvent()) {
                ev.getNextEvent(e);
                if (e.getEventType() == android.app.usage.UsageEvents.Event.ACTIVITY_RESUMED
                        || e.getEventType() == 1) {
                    top = e.getPackageName();
                }
            }
            String games = Prefs.str("games", "");
            if (top != null && games.contains(top)) {
                lastBoost = System.currentTimeMillis();
                Shell.execSync("am trim-memory " + top + " RUNNING_LOW");
                Shell.execSync("am kill-all");
            }
        } catch (Exception ignored) { }
    }

    @Override
    public void onDestroy() {
        running = false;
        if (handler != null && sampler != null) handler.removeCallbacks(sampler);
        if (hud != null) {
            try { wm.removeView(hud); } catch (Exception ignored) { }
            hud = null;
        }
        super.onDestroy();
    }
}
