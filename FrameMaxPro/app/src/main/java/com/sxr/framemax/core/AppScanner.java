package com.sxr.framemax.core;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import java.util.ArrayList;
import java.util.List;

public class AppScanner {
    public static class AppInfo {
        public final String pkg, label;
        public final boolean game;
        public AppInfo(String pkg, String label, boolean game) {
            this.pkg = pkg; this.label = label; this.game = game;
        }
    }

    private static final String[] GAME_HINTS = {
            "game", "freefire", "garena", "pubg", "tencent", "mlbb", "mobilelegends",
            "genshin", "codm", "efootball", "fifa", "roblox", "minecraft"
    };

    public static List<AppInfo> userApps(Context c) {
        PackageManager pm = c.getPackageManager();
        List<AppInfo> out = new ArrayList<>();
        List<ApplicationInfo> all = pm.getInstalledApplications(0);
        for (ApplicationInfo ai : all) {
            if (ai.packageName.equals(c.getPackageName())) continue;
            if (pm.getLaunchIntentForPackage(ai.packageName) == null) continue;
            if ((ai.flags & ApplicationInfo.FLAG_SYSTEM) != 0
                    && (ai.flags & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0) continue;
            boolean game = ai.category == ApplicationInfo.CATEGORY_GAME;
            if (!game) {
                String lp = (ai.packageName + " " + pm.getApplicationLabel(ai)).toLowerCase();
                for (String h : GAME_HINTS) if (lp.contains(h)) { game = true; break; }
            }
            out.add(new AppInfo(ai.packageName, String.valueOf(pm.getApplicationLabel(ai)), game));
        }
        out.sort((a, b) -> Boolean.compare(b.game, a.game));
        return out;
    }

    public static List<AppInfo> games(Context c) {
        List<AppInfo> games = new ArrayList<>();
        for (AppInfo a : userApps(c)) if (a.game) games.add(a);
        return games;
    }
}
