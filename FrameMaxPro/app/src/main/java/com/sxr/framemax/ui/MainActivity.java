package com.sxr.framemax.ui;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.sxr.framemax.R;
import com.sxr.framemax.core.FpsReader;
import com.sxr.framemax.overlay.OverlayService;
import com.sxr.framemax.permission.Permissions;
import com.sxr.framemax.shizuku.ShizukuManager;
import com.sxr.framemax.util.Prefs;
import com.sxr.framemax.view.LineGraphView;

public class MainActivity extends Activity {
    private TextView heroStatus, fpsValue;
    private LineGraphView graph;
    private final Handler h = new Handler(Looper.getMainLooper());
    private boolean sampling = false;
    private Runnable permissionListener = () -> { };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String crash = Prefs.str("last_crash", "");
        if (!crash.isEmpty()) {
            String shortCrash = crash.length() > 220 ? crash.substring(0, 220) : crash;
            Ui.toast(this, "Last crash: " + shortCrash.replace('\n', ' '));
            Prefs.put("last_crash", "");
        }
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(Permissions.notifPerm(), 10);
        }
        rikka.shizuku.Shizuku.addRequestPermissionResultListener((req, result) ->
                ShizukuManager.get().onPermissionResult(result == 0));

        LinearLayout root = Ui.col(this);
        root.addView(Ui.title(this, "FrameMax Pro"));

        LinearLayout hero = Ui.card(this);
        heroStatus = Ui.text(this, "Inactive", Ui.DIM, 22);
        heroStatus.setTypeface(null, android.graphics.Typeface.BOLD);
        hero.addView(heroStatus);
        hero.addView(Ui.label(this, "Floating FPS Overlay (Shizuku)"));
        LinearLayout hr = Ui.row(this);
        Button start = Ui.button(this, "Start Overlay", Ui.RED, 0xFFFFFFFF);
        Button stop = Ui.button(this, "Stop Overlay", Ui.CARD, Ui.DIM);
        start.setOnClickListener(v -> startOverlay());
        stop.setOnClickListener(v -> OverlayService.stop(this));
        hr.addView(start, new LinearLayout.LayoutParams(0, -2, 1));
        hr.addView(stop, new LinearLayout.LayoutParams(0, -2, 1));
        hero.addView(hr);
        root.addView(hero);

        LinearLayout gcard = Ui.card(this);
        gcard.addView(Ui.label(this, "Live FPS (SurfaceFlinger)"));
        fpsValue = Ui.text(this, "--", Ui.RED2, 34);
        fpsValue.setTypeface(null, android.graphics.Typeface.BOLD);
        gcard.addView(fpsValue);
        graph = new LineGraphView(this);
        graph.setMinimumHeight(Ui.dp(this, 110));
        gcard.addView(graph);
        root.addView(gcard);

        root.addView(Ui.label(this, "Quick Access"));
        root.addView(gridBtn("Metrics", () -> startActivity(new Intent(this, MetricsActivity.class))));
        root.addView(gridBtn("Theme / Appearance", () -> startActivity(new Intent(this, AppearanceActivity.class))));
        root.addView(gridBtn("Performance", () -> startActivity(new Intent(this, PerformanceActivity.class))));
        root.addView(gridBtn("Shizuku", () -> startActivity(new Intent(this, ShizukuActivity.class))));
        root.addView(gridBtn("Advanced Tweaks", () -> startActivity(new Intent(this, TweaksActivity.class))));

        root.addView(Ui.label(this, "Tools"));
        root.addView(gridBtn("Thermal Diagnostics", () -> startActivity(new Intent(this, ThermalActivity.class))));
        root.addView(gridBtn("Session Logs", () -> startActivity(new Intent(this, LogsActivity.class))));
        root.addView(gridBtn("Games & Freeze", () -> startActivity(new Intent(this, GamesActivity.class))));
        root.addView(gridBtn("Touch & Gyro Calibrator", () -> startActivity(new Intent(this, CalibratorActivity.class))));

        setContentView(Ui.scroll(this, root));
    }

    private Button gridBtn(String label, Runnable onClick) {
        Button b = Ui.button(this, label, Ui.CARD, Ui.TXT);
        b.setOnClickListener(v -> onClick.run());
        return b;
    }

    private void startOverlay() {
        if (!ShizukuManager.get().ready()) {
            ShizukuManager.get().request(() -> runOnUiThread(() -> {
                if (ShizukuManager.get().ready()) startOverlay();
                else Ui.toast(this, "Shizuku belum terhubung. Buka menu Shizuku.");
            }));
            return;
        }
        if (!Permissions.hasOverlay(this)) {
            startActivity(Permissions.overlayIntent(this));
            return;
        }
        OverlayService.start(this);
    }

    private final Runnable tick = new Runnable() {
        @Override public void run() {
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
    protected void onResume() {
        super.onResume();
        sampling = true;
        h.post(tick);
    }

    @Override
    protected void onPause() {
        super.onPause();
        h.removeCallbacks(tick);
    }
}
