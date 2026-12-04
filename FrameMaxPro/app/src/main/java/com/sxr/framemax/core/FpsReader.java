package com.sxr.framemax.core;

import com.sxr.framemax.shizuku.Shell;
import java.util.ArrayList;
import java.util.List;

public class FpsReader {
    public static float read() {
        String[] r = Shell.execSync("dumpsys SurfaceFlinger --latency");
        if (!Shell.ok(r)) return 0f;
        return parse(r[1]);
    }

    public static float parse(String out) {
        String[] lines = out.split("\n");
        List<Long> presents = new ArrayList<>();
        for (int i = 1; i < lines.length && presents.size() < 40; i++) {
            String[] p = lines[i].trim().split("\\s+");
            if (p.length < 2) continue;
            try {
                long actual = Long.parseLong(p[1]);
                if (actual > 0) presents.add(actual);
            } catch (NumberFormatException ignored) { }
        }
        if (presents.size() < 3) return 0f;
        long sum = 0;
        int n = 0;
        for (int i = 1; i < presents.size(); i++) {
            long d = presents.get(i) - presents.get(i - 1);
            if (d > 1_000_000 && d < 500_000_000) {
                sum += d;
                n++;
            }
        }
        if (n == 0) return 0f;
        return (float) (1e9 / (sum / (double) n));
    }
}
