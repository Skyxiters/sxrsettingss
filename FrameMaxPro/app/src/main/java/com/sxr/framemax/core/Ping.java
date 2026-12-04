package com.sxr.framemax.core;

import com.sxr.framemax.shizuku.Shell;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Ping {
    public static String test(String host) {
        String[] r = Shell.execSync("ping -c 3 -W 2 " + host);
        if (!Shell.ok(r)) return "timeout";
        Matcher m = Pattern.compile("= ([0-9.]+)/([0-9.]+)/([0-9.]+)").matcher(r[1]);
        if (m.find()) {
            return m.group(2) + " ms avg (" + m.group(1) + " min / " + m.group(3) + " max)";
        }
        return "no reply";
    }
}
