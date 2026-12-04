package com.sxr.framemax.ui;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.StatFs;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.sxr.framemax.core.Ping;
import com.sxr.framemax.shizuku.ShizukuManager;
import com.sxr.framemax.util.Prefs;

import java.util.UUID;

public class DashboardView extends LinearLayout {

    private static final int ORANGE = 0xFFFF8C1A;
    private static final int CARD_A = 0xFF1B1B20;
    private static final int CARD_B = 0xFF121215;
    private static final int TXT = 0xFFF2F2F2;
    private static final int DIM = 0xFF8E8E96;

    private final Activity activity;
    private final Handler h = new Handler(Looper.getMainLooper());

    private TextView tvServiceState, tvTimer, tvPid, tvUid, tvVer;
    private TextView tvLevelBig, tvLevelSub, tvLevelCheck;
    private TextView tvRam, tvRamTotal, tvStorage, tvStorageTotal, tvCpu, tvPing;

    public DashboardView(Activity a) {
        super(a);
        activity = a;
        setOrientation(VERTICAL);
        setPadding(Ui.dp(a, 14), Ui.dp(a, 10), Ui.dp(a, 14), Ui.dp(a, 20));
        setBackgroundColor(0xFF0A0A0C);

        LinearLayout top = new LinearLayout(a);
        top.setOrientation(HORIZONTAL);
        LinearLayout keyCard = buildKeyCard();
        LinearLayout levelCard = buildLevelCard();
        top.addView(keyCard, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        top.addView(gap(a), new LayoutParams(Ui.dp(a, 10), LayoutParams.WRAP_CONTENT));
        top.addView(levelCard, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        addView(top);

        addView(section("Layanan Pengguna"));
        addView(buildServiceCard());

        addView(section("Pemantauan Real-time"));
        addView(buildDeviceCard());

        LinearLayout ramCard = buildStatCard("Penggunaan RAM");
        tvRam = statValue(ramCard);
        tvRamTotal = statSub(ramCard);
        LinearLayout stCard = buildStatCard("Penyimpanan");
        tvStorage = statValue(stCard);
        tvStorage.setTextColor(Color.WHITE);
        tvStorageTotal = statSub(stCard);
        addView(gridRow(ramCard, stCard));

        LinearLayout cpuCard = buildStatCard("CPU");
        tvCpu = statValue(cpuCard);
        tvCpu.setTextColor(Color.WHITE);
        statSub(cpuCard).setText("per-core live");
        LinearLayout pingCard = buildStatCard("Ping");
        tvPing = statValue(pingCard);
        statSub(pingCard).setText("1.1.1.1");
        addView(gridRow(cpuCard, pingCard));

        h.post(tick);
    }

    private LinearLayout gridRow(LinearLayout c1, LinearLayout c2) {
        LinearLayout g = new LinearLayout(getContext());
        g.setOrientation(HORIZONTAL);
        LayoutParams lp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(getContext(), 10);
        g.addView(c1, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        g.addView(new LinearLayout(getContext()),
                new LayoutParams(Ui.dp(getContext(), 10), LayoutParams.WRAP_CONTENT));
        g.addView(c2, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout w = new LinearLayout(getContext());
        w.setOrientation(VERTICAL);
        w.addView(g, lp);
        return w;
    }

    private LinearLayout gap(Context c) {
        return new LinearLayout(c);
    }

    private GradientDrawable cardBg() {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{CARD_A, CARD_B});
        d.setCornerRadius(Ui.dp(getContext(), 14));
        d.setStroke(1, 0xFF232329);
        return d;
    }

    private LinearLayout card() {
        LinearLayout l = new LinearLayout(getContext());
        l.setOrientation(VERTICAL);
        l.setBackground(cardBg());
        int p = Ui.dp(getContext(), 14);
        l.setPadding(p, p, p, p);
        return l;
    }

    private TextView text(String s, int color, float size, boolean bold) {
        TextView t = new TextView(getContext());
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(size);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private LinearLayout buildKeyCard() {
        LinearLayout c = card();
        c.addView(text("Gratis", TXT, 12, false));
        TextView key = text(prefsKey(), TXT, 19, true);
        key.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        key.setPadding(0, Ui.dp(getContext(), 6), 0, Ui.dp(getContext(), 2));
        c.addView(key);
        c.addView(text("Berlaku Sampai: Lifetime", DIM, 11, false));
        c.addView(text(" ", DIM, 6, false));

        GradientDrawable ob = new GradientDrawable();
        ob.setCornerRadius(Ui.dp(getContext(), 22));
        ob.setColor(ORANGE);
        TextView btn = new TextView(getContext());
        btn.setText("BELI / PERBARUI");
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(13);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(ob);
        btn.setPadding(0, Ui.dp(getContext(), 11), 0, Ui.dp(getContext(), 11));
        btn.setOnClickListener(v -> Ui.toast(getContext(),
                "Lisensi: " + prefsKey() + " - Lifetime. Hubungi admin untuk upgrade."));
        c.addView(btn, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        return c;
    }

    private String prefsKey() {
        String k = Prefs.str("user_key", "");
        if (k.isEmpty()) {
            k = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
            Prefs.put("user_key", k);
        }
        return k;
    }

    private LinearLayout buildLevelCard() {
        LinearLayout c = card();
        c.addView(text("Level Lingkungan", TXT, 12, false));
        LinearLayout lv = new LinearLayout(getContext());
        lv.setOrientation(HORIZONTAL);
        lv.setGravity(Gravity.BOTTOM);
        tvLevelBig = text("0", ORANGE, 34, true);
        lv.addView(tvLevelBig);
        TextView slash = text(" / 3", TXT, 14, false);
        slash.setPadding(Ui.dp(getContext(), 4), 0, 0, Ui.dp(getContext(), 6));
        lv.addView(slash);
        lv.setPadding(0, Ui.dp(getContext(), 6), 0, 0);
        c.addView(lv);
        tvLevelSub = text("Level 0", ORANGE, 11, false);
        c.addView(tvLevelSub);
        tvLevelCheck = text("\u2713", 0xFF55555C, 24, true);
        tvLevelCheck.setGravity(Gravity.END);
        c.addView(tvLevelCheck, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        return c;
    }

    private TextView section(String s) {
        TextView t = text(s, TXT, 14, true);
        t.setPadding(Ui.dp(getContext(), 2), Ui.dp(getContext(), 16), 0, Ui.dp(getContext(), 8));
        return t;
    }

    private LinearLayout buildServiceCard() {
        LinearLayout c = card();
        LinearLayout head = new LinearLayout(getContext());
        head.setOrientation(HORIZONTAL);
        TextView t1 = text("Layanan Pengguna", TXT, 13, false);
        tvServiceState = text("Nonaktif", DIM, 13, false);
        head.addView(t1, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        head.addView(tvServiceState);
        c.addView(head);

        tvTimer = text("00:00:00", ORANGE, 30, true);
        tvTimer.setPadding(0, Ui.dp(getContext(), 10), 0, 0);
        c.addView(tvTimer);
        c.addView(text("waktu aktif", DIM, 11, false));

        c.addView(text(" ", DIM, 8, false));
        LinearLayout meta = new LinearLayout(getContext());
        meta.setOrientation(HORIZONTAL);
        tvPid = text("PID --", DIM, 11, false);
        tvUid = text("UID --", DIM, 11, false);
        tvVer = text(appVersion(), DIM, 11, false);
        meta.addView(tvPid, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        meta.addView(tvUid, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        meta.addView(tvVer);
        c.addView(meta);
        return c;
    }

    private String appVersion() {
        try {
            return "Ver " + getContext().getPackageManager()
                    .getPackageInfo(getContext().getPackageName(), 0).versionName
                    + " (" + getContext().getPackageManager()
                    .getPackageInfo(getContext().getPackageName(), 0).versionCode + ")";
        } catch (Exception e) {
            return "Ver --";
        }
    }

    private LinearLayout buildDeviceCard() {
        LinearLayout c = card();
        c.addView(devRow("Perangkat", Build.MODEL));
        c.addView(devRow("Android", Build.VERSION.RELEASE));
        String abi = Build.SUPPORTED_ABIS != null && Build.SUPPORTED_ABIS.length > 0
                ? Build.SUPPORTED_ABIS[0] : "--";
        c.addView(devRow("ABI", abi));
        return c;
    }

    private LinearLayout devRow(String k, String v) {
        LinearLayout r = new LinearLayout(getContext());
        r.setOrientation(HORIZONTAL);
        r.setPadding(0, Ui.dp(getContext(), 3), 0, Ui.dp(getContext(), 3));
        TextView tvk = text(k, DIM, 12, false);
        TextView tvv = text(v, TXT, 12, true);
        r.addView(tvk, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f));
        r.addView(tvv);
        return r;
    }

    private LinearLayout buildStatCard(String label) {
        LinearLayout c = card();
        c.addView(text(label, DIM, 11, false));
        TextView v = text("--", ORANGE, 26, true);
        v.setPadding(0, Ui.dp(getContext(), 8), 0, Ui.dp(getContext(), 2));
        c.addView(v);
        TextView s = text("", DIM, 10, false);
        c.addView(s);
        c.setTag(new TextView[]{v, s});
        return c;
    }

    private TextView statValue(LinearLayout card) {
        return ((TextView[]) card.getTag())[0];
    }

    private TextView statSub(LinearLayout card) {
        return ((TextView[]) card.getTag())[1];
    }

    private int statPhase = 0;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            ShizukuManager sm = ShizukuManager.get();
            boolean ready = sm.ready();
            tvServiceState.setText(ready ? "Aktif" : "Nonaktif");
            tvServiceState.setTextColor(ready ? Color.WHITE : DIM);
            if (ready && sm.readyAt() > 0) {
                long elapsed = (android.os.SystemClock.elapsedRealtime() - sm.readyAt()) / 1000;
                tvTimer.setText(String.format("%02d:%02d:%02d",
                        elapsed / 3600, (elapsed % 3600) / 60, elapsed % 60));
                tvPid.setText("PID " + sm.servicePid());
                tvUid.setText("UID " + sm.serviceUid());
                tvLevelBig.setText("3");
                tvLevelSub.setText("Level 3");
                tvLevelCheck.setTextColor(ORANGE);
            } else {
                tvTimer.setText("00:00:00");
                tvPid.setText("PID --");
                tvUid.setText("UID --");
                tvLevelBig.setText("0");
                tvLevelSub.setText("Level 0");
                tvLevelCheck.setTextColor(0xFF55555C);
            }
            if (statPhase++ % 2 == 0) refreshStats();
            h.postDelayed(this, 1000);
        }
    };

    private void refreshStats() {
        ActivityManager am = (ActivityManager) getContext()
                .getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        int ramPct = (int) (100f * (mi.totalMem - mi.availMem) / mi.totalMem);
        tvRam.setText(ramPct + "%");
        tvRamTotal.setText("Total " + (mi.totalMem / (1024L * 1024L * 1024L)) + " GB");

        try {
            StatFs sf = new StatFs(Environment.getDataDirectory().getPath());
            long total = sf.getTotalBytes();
            long free = sf.getAvailableBytes();
            tvStorage.setText((int) (100f * (total - free) / total) + "%");
            tvStorageTotal.setText("Total " + (total / (1024L * 1024L * 1024L)) + " GB");
        } catch (Exception e) {
            tvStorage.setText("--");
        }

        new Thread(() -> {
            long khz = readFirstCoreFreq();
            h.post(() -> {
                if (khz > 0) {
                    tvCpu.setText(String.format("%.2f GHz", khz / 1_000_000.0));
                } else {
                    tvCpu.setText("--");
                }
            });
        }).start();

        if (statPhase % 6 == 2) {
            new Thread(() -> {
                String p = Ping.test("1.1.1.1");
                String ms = p.contains(" ms") ? p.split(" ms")[0] + " ms" : "--";
                h.post(() -> tvPing.setText(ms));
            }).start();
        }
    }

    private static long readFirstCoreFreq() {
        try {
            java.io.RandomAccessFile f = new java.io.RandomAccessFile(
                    "/sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq", "r");
            long v = Long.parseLong(f.readLine().trim());
            f.close();
            return v;
        } catch (Exception e) {
            return -1;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        h.removeCallbacksAndMessages(null);
    }
}
