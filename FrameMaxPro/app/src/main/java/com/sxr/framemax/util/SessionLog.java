package com.sxr.framemax.util;

import android.content.Context;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SessionLog {
    public static class Entry {
        public final String time, cmd;
        public final boolean ok;
        public final String output;
        public Entry(String time, String cmd, boolean ok, String output) {
            this.time = time; this.cmd = cmd; this.ok = ok; this.output = output;
        }
        public String line() { return (ok ? "[OK] " : "[FAIL] ") + time + "  $ " + cmd; }
    }

    private static final List<Entry> ENTRIES = new ArrayList<>();
    private static final int MAX = 300;
    private static SimpleDateFormat fmt;

    public static void init(Context c) {
        fmt = new SimpleDateFormat("HH:mm:ss", Locale.US);
        String saved = Prefs.str("session_log", "");
        if (!saved.isEmpty()) {
            for (String line : saved.split("\n")) {
                String[] p = line.split("\t", 4);
                if (p.length == 4) ENTRIES.add(new Entry(p[0], p[2], "1".equals(p[1]), p[3]));
            }
        }
    }

    public static synchronized void add(String cmd, boolean ok, String output) {
        if (output != null && output.length() > 800) output = output.substring(0, 800);
        ENTRIES.add(0, new Entry(fmt.format(new Date()), cmd, ok, output == null ? "" : output));
        while (ENTRIES.size() > MAX) ENTRIES.remove(ENTRIES.size() - 1);
        StringBuilder sb = new StringBuilder();
        for (int i = ENTRIES.size() - 1; i >= 0; i--) {
            Entry e = ENTRIES.get(i);
            sb.append(e.time).append('\t').append(e.ok ? '1' : '0').append('\t')
              .append(e.cmd).append('\t').append(e.output).append('\n');
        }
        Prefs.put("session_log", sb.toString());
    }

    public static List<Entry> all() { return new ArrayList<>(ENTRIES); }
}
