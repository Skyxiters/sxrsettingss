package com.sxr.framemax.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.sxr.framemax.permission.Permissions;
import com.sxr.framemax.shizuku.ShizukuManager;
import com.sxr.framemax.util.SessionLog;

public class InfoView extends LinearLayout {

    private final Activity activity;
    private TextView tvShizuku;

    public InfoView(Activity a) {
        super(a);
        activity = a;
        setOrientation(VERTICAL);
        setPadding(Ui.dp(a, 14), Ui.dp(a, 10), Ui.dp(a, 14), Ui.dp(a, 20));
        setBackgroundColor(0xFF0A0A0C);

        addView(head("Aplikasi"));
        addView(info("Nama", "FrameMax Pro"));
        addView(info("Versi", version()));
        addView(info("Paket", "com.sxr.framemax"));
        addView(info("Perangkat", Build.MANUFACTURER + " " + Build.MODEL));
        addView(info("Android", Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + ")"));

        addView(head("Status Shizuku"));
        tvShizuku = info("Koneksi", "--");
        addView(tvShizuku);
        addView(info("Izin", ShizukuManager.get().granted() ? "Diberikan" : "Belum"));
        addView(info("UserService", ShizukuManager.get().ready() ? "Terhubung" : "Terputus"));

        addView(head("Panduan Shizuku"));
        addView(step("1. Instal aplikasi Shizuku (Play Store atau shizuku.rikka.jp)."));
        addView(step("2. Android 11+: aktifkan Wireless Debugging lalu pairing di app Shizuku."));
        addView(step("3. Android 9-10: jalankan 'adb shell sh /sdcard/Android/data/moe.shizuku.privileged.api/start.sh'."));
        addView(step("4. Kembali ke app ini, grant izin, lalu Start Overlay di tab Tools."));

        Button grant = Ui.button(activity, "Request Shizuku Permission", Ui.RED, 0xFFFFFFFF);
        grant.setOnClickListener(v -> ShizukuManager.get().request(() ->
                activity.runOnUiThread(this::refresh)));
        addView(grant);

        Button overlays = Ui.button(activity, "Izin Overlay Sistem", Ui.CARD, Ui.TXT);
        overlays.setOnClickListener(v -> {
            if (!Permissions.hasOverlay(activity)) {
                activity.startActivity(Permissions.overlayIntent(activity));
            } else {
                Ui.toast(activity, "Izin overlay sudah aktif");
            }
        });
        addView(overlays);

        Button usage = Ui.button(activity, "Izin Usage Access", Ui.CARD, Ui.TXT);
        usage.setOnClickListener(v -> {
            if (!Permissions.hasUsage(activity)) {
                activity.startActivity(Permissions.usageIntent());
            } else {
                Ui.toast(activity, "Izin usage access sudah aktif");
            }
        });
        addView(usage);

        Button openShizuku = Ui.button(activity, "Buka Aplikasi Shizuku", Ui.CARD, Ui.TXT);
        openShizuku.setOnClickListener(v -> {
            Intent i = activity.getPackageManager().getLaunchIntentForPackage("moe.shizuku.privileged.api");
            if (i != null) activity.startActivity(i);
            else Ui.toast(activity, "Shizuku belum terinstal");
        });
        addView(openShizuku);

        Button logs = Ui.button(activity, "Lihat Session Logs", Ui.CARD, Ui.TXT);
        logs.setOnClickListener(v -> activity.startActivity(new Intent(activity, LogsActivity.class)));
        addView(logs);

        addView(head("Tentang"));
        TextView about = Ui.text(activity,
                "Gaming optimizer non-root berbasis Shizuku.\n"
                        + "Perintah shell dieksekusi via Shizuku UserService (privilege shell/ADB, tanpa root).\n"
                        + "Total entri log: " + SessionLog.all().size(),
                Ui.DIM, 12);
        about.setPadding(Ui.dp(activity, 4), Ui.dp(activity, 4), Ui.dp(activity, 4), Ui.dp(activity, 12));
        addView(about);
    }

    private void refresh() {
        ShizukuManager sm = ShizukuManager.get();
        tvShizuku.setText(sm.ready() ? "Terhubung" : (sm.installed() ? "Terinstal" : "Tidak ada"));
    }

    private String version() {
        try {
            return activity.getPackageManager()
                    .getPackageInfo(activity.getPackageName(), 0).versionName;
        } catch (Exception e) {
            return "--";
        }
    }

    private TextView head(String s) {
        TextView t = Ui.label(activity, s.toUpperCase());
        t.setTextColor(0xFFFF8C1A);
        t.setTypeface(null, android.graphics.Typeface.BOLD);
        return t;
    }

    private TextView info(String k, String v) {
        LinearLayout r = new LinearLayout(activity);
        r.setOrientation(HORIZONTAL);
        r.setPadding(Ui.dp(activity, 4), Ui.dp(activity, 4), Ui.dp(activity, 4), Ui.dp(activity, 4));
        TextView tvk = Ui.text(activity, k, Ui.DIM, 13);
        TextView tvv = Ui.text(activity, v, Ui.TXT, 13);
        tvv.setTypeface(null, android.graphics.Typeface.BOLD);
        r.addView(tvk, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        r.addView(tvv);
        addView(r);
        return tvv;
    }

    private TextView step(String s) {
        TextView t = Ui.text(activity, s, Ui.DIM, 12);
        t.setPadding(Ui.dp(activity, 4), 0, Ui.dp(activity, 4), Ui.dp(activity, 6));
        return t;
    }
}
