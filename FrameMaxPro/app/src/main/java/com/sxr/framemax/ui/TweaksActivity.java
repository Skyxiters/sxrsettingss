package com.sxr.framemax.ui;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import com.sxr.framemax.shizuku.Shell;
import com.sxr.framemax.tweak.Tweak;
import com.sxr.framemax.tweak.Tweaks;
import com.sxr.framemax.util.Prefs;

public class TweaksActivity extends Activity {
    private String selectedFps = "90";
    private TextView fpsInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.col(this);
        root.addView(Ui.title(this, "Advanced Tweaks"));
        root.addView(Ui.text(this,
                "Semua perintah dieksekusi via Shizuku. Setiap tweak punya rollback.",
                Ui.DIM, 12));

        root.addView(Ui.label(this, "Force Rendering Refresh Rate"));
        fpsInfo = Ui.text(this, "Peak refresh lock: not set", Ui.DIM, 12);
        LinearLayout fr = Ui.row(this);
        for (String f : new String[]{"60", "90", "120"}) {
            Button b = Ui.button(this, f + " FPS", Ui.CARD, Ui.TXT);
            b.setOnClickListener(v -> {
                selectedFps = f;
                applyRefreshLock();
            });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
            p.rightMargin = Ui.dp(this, 4);
            fr.addView(b, p);
        }
        root.addView(fr);
        root.addView(fpsInfo);

        root.addView(Ui.label(this, "Tweaks (switch = apply, off = rollback)"));
        for (Tweak t : Tweaks.ALL) {
            LinearLayout card = Ui.card(this);
            TextView tv = Ui.text(this, t.label, Ui.TXT, 15);
            tv.setTypeface(null, Typeface.BOLD);
            card.addView(tv);
            card.addView(Ui.text(this, t.desc, Ui.DIM, 12));
            Switch sw = new Switch(this);
            sw.setChecked(Tweaks.enabled(t.id));
            sw.setText(t.id.equals("fixedperf") ? "Active" : "Enabled");
            sw.setTextColor(Ui.DIM);
            sw.setOnCheckedChangeListener((b, on) -> {
                Tweak tt = t;
                String cmd = on ? tt.apply : tt.rollback;
                Tweaks.setEnabled(tt.id, on);
                Shell.exec(cmd, (ok, code, output) -> runOnUiThread(() ->
                        Ui.toast(this, tt.label + (ok ? " OK" : " FAILED"))));
            });
            card.addView(sw);
            root.addView(card);
        }
        setContentView(Ui.scroll(this, root));
    }

    private void applyRefreshLock() {
        Shell.exec("settings put system peak_refresh_rate " + selectedFps, (ok, c, o) -> { });
        Shell.exec("settings put system min_refresh_rate " + selectedFps, (ok, c, o) -> { });
        Prefs.put("locked_fps", selectedFps);
        runOnUiThread(() -> fpsInfo.setText("Peak refresh lock: " + selectedFps + " FPS applied"));
    }
}
