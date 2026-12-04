package com.sxr.framemax.shizuku;
import com.sxr.framemax.IFrameMaxShell;

public class ShizukuUserServiceHolder {
    private static IFrameMaxShell service;
    public static void set(IFrameMaxShell s) { service = s; }
    public static IFrameMaxShell get() { return service; }
}
