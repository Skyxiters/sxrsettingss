package com.sxr.framemax.tweak;

import com.sxr.framemax.util.Prefs;
import java.util.ArrayList;
import java.util.List;

public class Tweaks {
    public static final List<Tweak> ALL = new ArrayList<>();
    static {
        ALL.add(new Tweak("thermal",
                "Bypass Thermal Throttling",
                "cmd thermalservice override-status 0. Auto-reset jika suhu > 55C.",
                "cmd thermalservice override-status 0",
                "cmd thermalservice reset"));
        ALL.add(new Tweak("phantom",
                "Disable Phantom Process Killer",
                "device_config max_phantom_processes = MAX_INT.",
                "device_config put activity_manager max_phantom_processes 2147483647",
                "device_config put activity_manager max_phantom_processes 32"));
        ALL.add(new Tweak("fixedperf",
                "Fixed Performance Governor",
                "Mode performa tetap (CPU/GPU boost konsisten).",
                "cmd power set-fixed-performance-mode-enabled true",
                "cmd power set-fixed-performance-mode-enabled false"));
        ALL.add(new Tweak("netpolicy",
                "Network Background Restrict",
                "Batasi data background app non-aktif via netpolicy.",
                "cmd netpolicy set restrict-background true",
                "cmd netpolicy set restrict-background false"));
        ALL.add(new Tweak("doze",
                "Doze Deep Idle Disable",
                "Cegah device masuk deep idle saat gaming session.",
                "dumpsys deviceidle disable",
                "dumpsys deviceidle enable"));
        ALL.add(new Tweak("privdns",
                "Network Optimization (Private DNS)",
                "Private DNS ke 1.1.1.1 untuk latensi resolusi lebih rendah.",
                "settings put global private_dns_mode hostname && settings put global private_dns_specifier one.one.one.one",
                "settings put global private_dns_mode off"));
    }

    public static boolean enabled(String id) { return Prefs.bool("tw_" + id, false); }
    public static void setEnabled(String id, boolean v) { Prefs.put("tw_" + id, v); }

    public static Tweak byId(String id) {
        for (Tweak t : ALL) if (t.id.equals(id)) return t;
        return null;
    }
}
