package com.sxr.framemax.util;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    private static SharedPreferences sp;
    public static void init(Context c) { sp = c.getSharedPreferences("framemax", 0); }
    public static SharedPreferences get() { return sp; }
    public static boolean bool(String k, boolean d) { return sp.getBoolean(k, d); }
    public static void put(String k, boolean v) { sp.edit().putBoolean(k, v).apply(); }
    public static String str(String k, String d) { return sp.getString(k, d); }
    public static void put(String k, String v) { sp.edit().putString(k, v).apply(); }
    public static int integer(String k, int d) { return sp.getInt(k, d); }
    public static void put(String k, int v) { sp.edit().putInt(k, v).apply(); }
}
