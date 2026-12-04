package com.sxr.framemax.permission;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;

public class Permissions {
    public static boolean hasOverlay(Context c) {
        return Settings.canDrawOverlays(c);
    }
    public static Intent overlayIntent(Context c) {
        return new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + c.getPackageName()));
    }
    public static boolean hasUsage(Context c) {
        return AppOpsCheck.check(c, AppOpsCheck.OP_USAGE_STATS);
    }
    public static Intent usageIntent() {
        return new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS);
    }
    public static boolean hasBattery(Context c) {
        return Build.VERSION.SDK_INT < 23;
    }
    public static Intent batteryIntent(Context c) {
        return new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                Uri.parse("package:" + c.getPackageName()));
    }
    public static boolean hasNotif(Context c) {
        if (Build.VERSION.SDK_INT < 33) return true;
        return c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }
    public static String[] notifPerm() {
        return new String[]{Manifest.permission.POST_NOTIFICATIONS};
    }
    public static boolean hasWriteSettings(Context c) {
        return Settings.System.canWrite(c);
    }
    public static Intent writeSettingsIntent(Context c) {
        return new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:" + c.getPackageName()));
    }
    public static boolean hasStorage() {
        return Build.VERSION.SDK_INT < 29 || Environment.isExternalStorageManager();
    }
}
