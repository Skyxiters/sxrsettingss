package com.sxr.framemax.tweak;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;

import com.sxr.framemax.shizuku.Shell;
import com.sxr.framemax.util.Prefs;

import java.util.ArrayList;
import java.util.List;

public class GamingMode {
    public interface Progress {
        void onStep(int done, int total, String label);
        void onDone(int applied, int failed);
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public static boolean isActive() { return Prefs.bool("gaming_active", false); }

    public static void activate(Context ctx, Progress cb) {
        run(ctx, true, cb);
    }

    public static void deactivate(Context ctx, Progress cb) {
        run(ctx, false, cb);
    }

    private static void run(Context ctx, boolean on, Progress cb) {
        List<Runnable> steps = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        if (on) {
            for (Tweak t : Tweaks.ALL) {
                if (Tweaks.enabled(t.id)) {
                    steps.add(() -> Shell.execSync(t.apply));
                    labels.add(t.label);
                }
            }
            if (Prefs.bool("opt_compile", false)) {
                steps.add(() -> compileAll(ctx));
                labels.add("Compile All Games (speed)");
            }
            if (Prefs.bool("opt_freeze", false)) {
                steps.add(() -> freezeAll(ctx));
                labels.add("Deep Freeze background apps");
            }
            steps.add(() -> Shell.execSync("am trim-memory ALL RUNNING_LOW"));
            labels.add("RAM trim all");
        } else {
            for (Tweak t : Tweaks.ALL) {
                if (Tweaks.enabled(t.id)) {
                    steps.add(() -> Shell.execSync(t.rollback));
                    labels.add("Rollback " + t.label);
                }
            }
            steps.add(() -> unfreezeAll(ctx));
            labels.add("Unsuspend frozen apps");
        }

        int total = steps.size();
        final int[] applied = {0};
        final int[] failed = {0};
        final int[] idx = {0};

        MAIN.post(() -> runStep(ctx, steps, labels, idx, applied, failed, total, on, cb));
    }

    private static void runStep(Context ctx, List<Runnable> steps, List<String> labels,
                                int[] idx, int[] applied, int[] failed,
                                int total, boolean on, Progress cb) {
        if (idx[0] >= total) {
            Prefs.put("gaming_active", on);
            int a = applied[0] - 0, f = failed[0];
            MAIN.post(() -> cb.onDone(a, f));
            return;
        }
        int i = idx[0];
        MAIN.post(() -> cb.onStep(i, total, labels.get(i)));
        boolean ok;
        if (labels.get(i).contains("Compile")) {
            ok = compileAll(ctx);
        } else if (labels.get(i).contains("Freeze")) {
            ok = freezeAll(ctx);
        } else if (labels.get(i).contains("Unsuspend")) {
            ok = unfreezeAll(ctx);
        } else if (labels.get(i).contains("RAM trim")) {
            ok = Shell.ok(Shell.execSync("am kill-all"));
        } else {
            Tweak t = findTweak(labels.get(i));
            String cmd = on ? (t != null ? t.apply : "") : (t != null ? t.rollback : "");
            ok = Shell.ok(Shell.execSync(cmd));
        }
        if (ok) applied[0]++; else failed[0]++;
        idx[0]++;
        MAIN.post(() -> runStep(ctx, steps, labels, idx, applied, failed, total, on, cb));
    }

    private static Tweak findTweak(String label) {
        for (Tweak t : Tweaks.ALL) {
            if (label.equals(t.label) || label.equals("Rollback " + t.label)) return t;
        }
        return null;
    }

    static boolean compileAll(Context ctx) {
        boolean ok = true;
        for (String pkg : Prefs.str("games", "").split(",")) {
            if (pkg.isEmpty()) continue;
            String[] r = Shell.execSync("cmd package compile -m speed -f " + pkg);
            if (!Shell.ok(r)) ok = false;
        }
        return ok;
    }

    static boolean freezeAll(Context ctx) {
        String whitelist = Prefs.str("whitelist", "");
        List<String> frozen = new ArrayList<>();
        PackageManager pm = ctx.getPackageManager();
        for (String pkg : Prefs.str("user_apps", "").split(",")) {
            if (pkg.isEmpty() || whitelist.contains(pkg)) continue;
            if (Shell.ok(Shell.execSync("pm suspend " + pkg))) frozen.add(pkg);
        }
        Prefs.put("frozen_list", String.join(",", frozen));
        return true;
    }

    static boolean unfreezeAll(Context ctx) {
        boolean ok = true;
        for (String pkg : Prefs.str("frozen_list", "").split(",")) {
            if (pkg.isEmpty()) continue;
            if (!Shell.ok(Shell.execSync("pm unsuspend " + pkg))) ok = false;
        }
        Prefs.put("frozen_list", "");
        return ok;
    }
}
