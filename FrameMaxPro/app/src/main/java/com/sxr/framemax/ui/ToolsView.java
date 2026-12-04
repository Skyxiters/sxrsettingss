package com.sxr.framemax.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.sxr.framemax.core.FpsReader;
import com.sxr.framemax.overlay.OverlayService;
import com.sxr.framemax.permission.Permissions;
import com.sxr.framemax.shizuku.ShizukuManager;
import com.sxr.framemax.view.LineGraphView;

public class ToolsView extends LinearLayout {

    private final Activity activity;
    private final Handler h = new Handler(Looper.getMainLooper());
    private TextView heroStatus, fpsValue;
    private LineGraphView graph;

    public ToolsView(Activity a) {
        super(a);
        activity = a;
        setOrientation(VERTICAL);
        setPadding(Ui.dp(a, 14), Ui.dp(a, 10), Ui.dp(a, 14), Ui.dp(a, 20));
        setBackgroundColor(0xFF0A0A0C);

        addView(sectionLabel("Overlay"));

        LinearLayout hero = Ui.card(activity);
        heroStatus = Ui.text(activity, "Inactive", Ui.DIM, 20);
        heroStatus.setTypeface(null, android.graphics.Typeface.BOLD);
        hero.addView(heroStatus);
        hero.addView(Ui.label(activity, "Floating FPS Overlay (Shizuku)"));
        LinearLayout hr = Ui.row(activity);
        Button start = Ui.button(activity, "Start Overlay", Ui.RED, 0xFFFFFFFF);
        Button stop = Ui.button(activity, "Stop Overlay", Ui.CARD, Ui.DIM);
        start.setOnClickListener(v -> startOverlay());
        stop.setOnClickListener(v -> OverlayService.stop(activity));
        hr.addView(start, new LinearLayout.LayoutParams(0, -2, 1));
        hr.addView(stop, new LinearLayout.LayoutParams(0, -2, 1));
        hero.addView(hr);
        addView(hero);

        LinearLayout gcard = Ui.card(activity);
        gcard.addView(Ui.label(activity, "Live FPS (SurfaceFlinger)"));
        fpsValue = Ui.text(activity, "--", Ui.RED2, 30);
        fpsValue.setTypeface(null, android.graphics.Typeface.BOLD);
        gcard.addView(fpsValue);
        graph = new LineGraphView(activity);
        graph.setMinimumHeight(Ui.dp(activity, 100));
        gcard.addView(graph);
        addView(gcard);

        addView(sectionLabel("Modul"));
        addView(navBtn("Advanced Tweaks", () -> activity.startActivity(new Intent(activity, TweaksActivity.class))));
        addView(navBtn("Performance Engine", () -> activity.startActivity(new Intent(activity, PerformanceActivity.class))));
        addView(navBtn("Thermal Diagnostics", () -> activity.startActivity(new Intent(activity, ThermalActivity.class))));
        addView(navBtn("Games & Freeze", () -> activity.startActivity(new Intent(activity, GamesActivity.class))));
        addView(navBtn("Touch & Gyro Calibrator", () -> activity.startActivity(new Intent(activity, CalibratorActivity.class))));
        addView(navBtn("Session Logs", () -> activity.startActivity(new Intent(activity, LogsActivity.class))));
        addView(navBtn("Metrics Detail", () -> activity.startActivity(new Intent(activity, MetricsActivity.class))));
        addView(navBtn("Appearance", () -> activity.startActivity(new Intent(activity, AppearanceActivity.class))));

        h.post(tick);
    }

    private TextView sectionLabel(String s) {
        TextView t = Ui.label(activity, s.toUpperCase());
        t.setTextColor(0xFFFF8C1A);
        t.setTypeface(null, android.graphics.Typeface.BOLD);
        return t;
    }

    private Button navBtn(String label, Runnable onClick) {
        Button b = Ui.button(activity, label, Ui.CARD, Ui.TXT);
        b.setOnClickListener(v -> onClick.run());
        addView(b);
        return b;
    }

    private void startOverlay() {
        if (!ShizukuManager.get().ready()) {
            ShizukuManager.get().request(() -> activity.runOnUiThread(() -> {
                if (ShizukuManager.get().ready()) startOverlay();
                else Ui.toast(activity, "Shizuku belum terhubung. Buka tab Info.");
            }));
            return;
        }
        if (!Permissions.hasOverlay(activity)) {
            activity.startActivity(Permissions.overlayIntent(activity));
            return;
        }
        OverlayService.start(activity);
    }

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            heroStatus.setText(OverlayService.isRunning() ? "Monitoring Active" : "Inactive");
            heroStatus.setTextColor(OverlayService.isRunning() ? 0xFF00E676 : Ui.DIM);
            new Thread(() -> {
                float fps = FpsReader.read();
                h.post(() -> {
                    if (fps > 0) {
                        fpsValue.setText(String.valueOf(Math.round(fps)));
                        graph.push(fps);
                    }
                });
            }).start();
            h.postDelayed(this, 1500);
        }
    };

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        h.removeCallbacksAndMessages(null);
    }
}
