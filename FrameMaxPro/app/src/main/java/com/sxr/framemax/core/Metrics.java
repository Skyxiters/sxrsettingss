package com.sxr.framemax.core;

import android.app.ActivityManager;
import android.content.Context;
import android.os.BatteryManager;

import com.sxr.framemax.shizuku.Shell;

public class Metrics {
    public static float cpuUsage() {
        try {
            String[] s1 = readStat();
            Thread.sleep(300);
            String[] s2 = readStat();
            if (s1 == null || s2 == null) return 0f;
            long idle1 = Long.parseLong(s1[4]) + Long.parseLong(s1[5]);
            long total1 = sum(s1);
            long idle2 = Long.parseLong(s2[4]) + Long.parseLong(s2[5]);
            long total2 = sum(s2);
            long dt = total2 - total1;
            if (dt <= 0) return 0f;
            return (1f - (idle2 - idle1) / (float) dt) * 100f;
        } catch (Exception e) {
            return 0f;
        }
    }

    private static String[] readStat() {
        byte[] b = new byte[512];
        try (java.io.FileInputStream in = new java.io.FileInputStream("/proc/stat")) {
            int n = in.read(b);
            if (n <= 0) return null;
            return new String(b, 0, n).split("\\s+");
        } catch (Exception e) {
            return null;
        }
    }

    private static long sum(String[] s) {
        long t = 0;
        for (int i = 1; i < Math.min(s.length, 9); i++) {
            try { t += Long.parseLong(s[i]); } catch (NumberFormatException ignored) { }
        }
        return t;
    }

    public static float ramPct(Context c) {
        ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        return (mi.totalMem - mi.availMem) * 100f / mi.totalMem;
    }

    public static String ramText(Context c) {
        ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        long used = mi.totalMem - mi.availMem;
        return gb(used) + " / " + gb(mi.totalMem);
    }

    private static String gb(long v) {
        return String.format("%.1fGB", v / 1073741824f);
    }

    public static float batteryTemp(Context c) {
        try {
            android.content.Intent i = c.registerReceiver(null,
                    new android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED));
            int t = i != null ? i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) : 0;
            return t > 0 ? t / 10f : 0f;
        } catch (Exception e) {
            return 0f;
        }
    }

    public static String cpuFreqs() {
        String[] r = Shell.execSync(
                "for f in /sys/devices/system/cpu/cpu*/cpufreq/scaling_cur_freq; do cat $f 2>/dev/null; echo -n ' '; done");
        return Shell.ok(r) ? r[1].trim() : "";
    }

    public static String thermalZones() {
        String[] r = Shell.execSync(
                "for z in /sys/class/thermal/thermal_zone*; do echo -n \"$type $(cat $z/temp 2>/dev/null) | \"; done 2>/dev/null");
        return Shell.ok(r) ? r[1] : "";
    }
}
