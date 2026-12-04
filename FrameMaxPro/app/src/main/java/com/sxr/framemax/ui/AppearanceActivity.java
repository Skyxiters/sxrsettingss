package com.sxr.framemax.ui;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import com.sxr.framemax.overlay.HudView;
import com.sxr.framemax.util.Prefs;

public class AppearanceActivity extends Activity {
    private HudView preview;
    private TextView alphaVal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.col(this);
        root.addView(Ui.title(this, "Theme / Appearance"));

        preview = new HudView(this);
        preview.setMinimumHeight(Ui.dp(this, 120));
        root.addView(preview);

        root.addView(Ui.label(this, "Transparency (alpha)"));
        alphaVal = Ui.text(this, "", Ui.DIM, 12);
        root.addView(alphaVal);
        SeekBar sb = new SeekBar(this);
        sb.setMax(255);
        sb.setProgress(Prefs.integer("hud_alpha", 160));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                Prefs.put("hud_alpha", p);
                alphaVal.setText("Alpha: " + p);
                apply();
            }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) { }
        });
        root.addView(sb);

        root.addView(Ui.label(this, "Background"));
        LinearLayout bgRow = Ui.row(this);
        String[] names = {"Black", "Navy", "Charcoal", "Clear"};
        int[] colors = {Color.BLACK, 0xFF0A1128, 0xFF1A1A1A, Color.TRANSPARENT};
        for (int i = 0; i < names.length; i++) {
            final int idx = i;
            Button b = Ui.button(this, names[i], Ui.CARD, Ui.TXT);
            b.setOnClickListener(v -> {
                Prefs.put("hud_bg", idx);
                apply();
            });
            bgRow.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
        }
        root.addView(bgRow);

        root.addView(Ui.label(this, "Border style"));
        LinearLayout bwRow = Ui.row(this);
        for (String[] o : new String[][]{{"None", "0"}, {"Thin", "2"}, {"Thick", "4"}}) {
            Button b = Ui.button(this, o[0], Ui.CARD, Ui.TXT);
            b.setOnClickListener(v -> {
                Prefs.put("hud_border_w", Integer.parseInt(o[1]));
                apply();
            });
            bwRow.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
        }
        root.addView(bwRow);

        root.addView(Ui.label(this, "Border color"));
        LinearLayout bcRow = Ui.row(this);
        for (String[] o : new String[][]{{"Red", "0xFFE50914"}, {"White", "0xFFFFFFFF"}, {"Gray", "0xFF9A9AA5"}}) {
            Button b = Ui.button(this, o[0], Ui.CARD, Ui.TXT);
            b.setOnClickListener(v -> {
                Prefs.put("hud_border_color", (int) Long.parseLong(o[1]));
                apply();
            });
            bcRow.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
        }
        root.addView(bcRow);

        setContentView(Ui.scroll(this, root));
        apply();
    }

    private void apply() {
        int alpha = Prefs.integer("hud_alpha", 160);
        int[] bgs = {Color.BLACK, 0xFF0A1128, 0xFF1A1A1A, Color.TRANSPARENT};
        preview.refreshStyle(bgs[Prefs.integer("hud_bg", 0)], alpha,
                Prefs.integer("hud_border_color", 0xFFE50914), Prefs.integer("hud_border_w", 2));
        alphaVal.setText("Alpha: " + alpha);
    }
}
