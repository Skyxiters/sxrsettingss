package com.sxr.framemax.ui;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.sxr.framemax.core.FpsReader;
import com.sxr.framemax.core.Metrics;
import com.sxr.framemax.core.Ping;
import com.sxr.framemax.overlay.OverlayService;
import com.sxr.framemax.permission.Permissions;
import com.sxr.framemax.shizuku.Shell;
import com.sxr.framemax.shizuku.ShizukuManager;
import com.sxr.framemax.tweak.GamingMode;
import com.sxr.framemax.tweak.Tweaks;
import com.sxr.framemax.util.Prefs;
import com.sxr.framemax.view.LineGraphView;
import com.sxr.framemax.view.SwipeActionButton;

public class PerformanceActivity extends Activity {
    private final Handler h = new Handler(Looper.getMainLooper());
    private LineGraphView gCpu, gRam, gFrame;
    private TextView tvFrame, statusDots, progressLabel;
    private ProgressBar progress;
    private SwipeActionButton boostMem, checkPing, resetDefaults;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.col(this);
        root.addView(Ui.title(this, "Performance Engine"));

        statusDots = Ui.text(this, "", Ui.DIM, 12);
        root.addView(statusDots);

        LinearLayout card1 = Ui.card(this);
        card1.addView(Ui.label(this, "Live Performance"));
        gCpu = graphIn(card1);
        gRam = graphIn(card1);
        card1.addView(Ui.label(this, "Frame Time"));
        tvFrame = Ui.text(this, "--", Ui.RED2, 20);
        tvFrame.setTypeface(null, android.graphics.Typeface.BOLD);
        card1.addView(tvFrame);
        gFrame = new LineGraphView(this);
        gFrame.setMinimumHeight(Ui.dp(this, 80));
        card1.addView(gFrame);
        root.addView(card1);

        root.addView(Ui.label(this, "Hardware Suite"));
        LinearLayout hw = Ui.card(this);
        hw.addView(Ui.text(this, "Universal scripts (Android 9-15). "
                + "OEM-specific override tidak tersedia; fallback universal dipakai.", Ui.DIM, 12));
        for (String[] o : new String[][]{
                {"power_override", "Override Daya (fixed perf saat gaming mode)"},
                {"touch_boost", "Touch Boost (netpolicy prioritize pkg gaming)"},
                {"sched_boost", "Scheduler Boost (fixed perf mode)"}}) {
            android.widget.Switch sw = new android.widget.Switch(this);
            sw.setText(o[1]);
            sw.setTextColor(Ui.TXT);
            sw.setChecked(Prefs.bool(o[0], false));
            sw.setOnCheckedChangeListener((b, on) -> {
                Prefs.put(o[0], on);
                String cmd = on
                        ? "cmd power set-fixed-performance-mode-enabled true"
                        : "cmd power set-fixed-performance-mode-enabled false";
                Shell.exec(cmd, (ok, c, out) -> runOnUiThread(() ->
                        Ui.toast(this, (ok ? "OK" : "FAILED") + ": " + o[1])));
            });
            hw.addView(sw);
        }
        root.addView(hw);

        root.addView(Ui.label(this, "Performance Tools"));
        Button addGames = Ui.button(this, "Add All Games", Ui.CARD, Ui.TXT);
        addGames.setOnClickListener(v -> {
            StringBuilder sb = new StringBuilder();
            for (com.sxr.framemax.core.AppScanner.AppInfo g
                    : com.sxr.framemax.core.AppScanner.games(this)) {
                sb.append(g.pkg).append(',');
            }
            Prefs.put("games", sb.toString());
            Ui.toast(this, "Games registered: " + com.sxr.framemax.core.AppScanner.games(this).size());
        });
        root.addView(addGames);

        Button compileAll = Ui.button(this, "Compile All (speed profile)", Ui.CARD, Ui.TXT);
        compileAll.setOnClickListener(v -> {
            Ui.toast(this, "Compiling...");
            new Thread(() -> {
                int ok = 0, fail = 0;
                for (String pkg : Prefs.str("games", "").split(",")) {
                    if (pkg.isEmpty()) continue;
                    if (Shell.ok(Shell.execSync("cmd package compile -m speed -f " + pkg))) ok++;
                    else fail++;
                }
                int fOk = ok, fFail = fail;
                runOnUiThread(() -> Ui.toast(this, "Compile done: " + fOk + " OK, " + fFail + " failed"));
            }).start();
        });
        root.addView(compileAll);

        root.addView(Ui.label(this, "Gaming Mode"));
        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        root.addView(progress);
        progressLabel = Ui.text(this, "", Ui.DIM, 12);
        root.addView(progressLabel);
        Button activate = Ui.button(this, "Activate Gaming Mode", Ui.RED, 0xFFFFFFFF);
        activate.setOnClickListener(v -> runGaming(true));
        root.addView(activate);
        Button deactivate = Ui.button(this, "Deactivate Gaming Mode", Ui.CARD, Ui.TXT);
        deactivate.setOnClickListener(v -> runGaming(false));
        root.addView(deactivate);

        root.addView(Ui.label(this, "Custom Swipe Actions"));
        boostMem = new SwipeActionButton(this, "Swipe to Boost Memory");
        boostMem.setOnSwipe(() -> {
            Shell.exec("am kill-all", (ok, c, o) -> { });
            Shell.exec("cmd activity trim-memory RUNNING_LOW", (ok, c, o) ->
                    runOnUiThread(() -> Ui.toast(this, ok ? "Memory boosted" : "Boost failed")));
        });
        root.addView(boostMem, new LinearLayout.LayoutParams(-1, Ui.dp(this, 56)));

        checkPing = new SwipeActionButton(this, "Swipe to Check Ping");
        checkPing.setOnSwipe(() -> new Thread(() -> {
            String r1 = Ping.test("1.1.1.1");
            String r2 = Ping.test("8.8.8.8");
            runOnUiThread(() -> Ui.toast(this, "1.1.1.1: " + r1 + " | 8.8.8.8: " + r2));
        }).start());
        root.addView(checkPing, new LinearLayout.LayoutParams(-1, Ui.dp(this, 56)));

        resetDefaults = new SwipeActionButton(this, "Swipe to Reset Device Defaults");
        resetDefaults.setOnSwipe(() -> new Thread(() -> {
            int ok = 0, fail = 0;
            for (com.sxr.framemax.tweak.Tweak t : Tweaks.ALL) {
                if (Shell.ok(Shell.execSync(t.rollback))) ok++; else fail++;
            }
            GamingMode.deactivate(this, new GamingMode.Progress() {
                @Override public void onStep(int d, int t, String l) { }
                @Override public void onDone(int a, int f) { }
            });
            Shell.execSync("settings delete system peak_refresh_rate");
            Shell.execSync("settings delete system min_refresh_rate");
            int fOk = ok, fFail = fail;
            runOnUiThread(() -> Ui.toast(this, "Reset: " + fOk + " rolled back, " + fFail + " failed"));
        }).start());
        root.addView(resetDefaults, new LinearLayout.LayoutParams(-1, Ui.dp(this, 56)));

        setContentView(Ui.scroll(this, root));
    }

    private LineGraphView graphIn(LinearLayout card) {
        card.addView(Ui.label(this, "CPU / RAM"));
        LineGraphView g = new LineGraphView(this);
        g.setMinimumHeight(Ui.dp(this, 70));
        card.addView(g);
        return g;
    }

    private void runGaming(boolean on) {
        progress.setProgress(0);
        GamingMode.Progress cb = new GamingMode.Progress() {
            @Override public void onStep(int done, int total, String label) {
                progress.setMax(total);
                progress.setProgress(done);
                progressLabel.setText(label);
            }
            @Override public void onDone(int applied, int failed) {
                progressLabel.setText("Result: Applied " + applied + " - Failed " + failed);
                Ui.toast(PerformanceActivity.this,
                        (on ? "Gaming Mode ON: " : "Gaming Mode OFF: ")
                                + "Applied " + applied + " - " + failed + " Failed");
            }
        };
        if (on) GamingMode.activate(this, cb); else GamingMode.deactivate(this, cb);
    }

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            ShizukuManager m = ShizukuManager.get();
            NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            statusDots.setText("[Shizuku: " + (m.ready() ? "ON" : "OFF") + "]  "
                    + "[Write: " + (m.granted() ? "YES" : "NO") + "]  "
                    + "[DND Policy: " + (nm.isNotificationPolicyAccessGranted() ? "YES" : "NO") + "]  "
                    + "[Notif FGS: " + (OverlayService.isRunning() ? "YES" : "NO") + "]");
            new Thread(() -> {
                float cpu = Metrics.cpuUsage();
                float ram = Metrics.ramPct(PerformanceActivity.this);
                float fps = FpsReader.read();
                h.post(() -> {
                    gCpu.push(cpu);
                    gRam.push(ram);
                    if (fps > 0) {
                        tvFrame.setText(String.format("%.1f ms", 1000f / fps));
                        gFrame.push(1000f / fps);
                    }
                });
            }).start();
            h.postDelayed(this, 1500);
        }
    };

    @Override
    protected void onResume() { super.onResume(); tick.run(); }
    @Override
    protected void onPause() { h.removeCallbacksAndMessages(null); }
}
