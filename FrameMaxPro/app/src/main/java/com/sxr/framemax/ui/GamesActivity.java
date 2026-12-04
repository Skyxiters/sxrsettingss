package com.sxr.framemax.ui;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import com.sxr.framemax.core.AppScanner;
import com.sxr.framemax.shizuku.Shell;
import com.sxr.framemax.util.Prefs;

import java.util.List;

public class GamesActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.col(this);
        root.addView(Ui.title(this, "Game Launcher & Deep Freeze"));

        Switch boostLaunch = new Switch(this);
        boostLaunch.setText("Boost RAM on Launch (saat overlay aktif)");
        boostLaunch.setTextColor(Ui.TXT);
        boostLaunch.setChecked(Prefs.bool("boost_on_launch", false));
        boostLaunch.setOnCheckedChangeListener((b, on) -> Prefs.put("boost_on_launch", on));
        root.addView(boostLaunch);

        Button addGames = Ui.button(this, "Add All Games (deteksi otomatis)", Ui.RED, 0xFFFFFFFF);
        addGames.setOnClickListener(v -> {
            List<AppScanner.AppInfo> games = AppScanner.games(this);
            StringBuilder sb = new StringBuilder();
            for (AppScanner.AppInfo g : games) sb.append(g.pkg).append(',');
            Prefs.put("games", sb.toString());
            Ui.toast(this, games.size() + " games registered");
            recreate();
        });
        root.addView(addGames);

        LinearLayout gamesCard = Ui.card(this);
        gamesCard.addView(Ui.text(this, "Registered Games", Ui.TXT, 14));
        String games = Prefs.str("games", "");
        if (games.isEmpty()) {
            gamesCard.addView(Ui.text(this, "Belum ada game terdaftar.", Ui.DIM, 12));
        } else {
            for (String pkg : games.split(",")) {
                if (pkg.isEmpty()) continue;
                TextView tv = Ui.text(this, "- " + pkg, Ui.DIM, 12);
                tv.setTypeface(Typeface.MONOSPACE);
                gamesCard.addView(tv);
            }
        }
        root.addView(gamesCard);

        root.addView(Ui.label(this, "App Whitelist (kebal freeze)"));
        LinearLayout wl = Ui.card(this);
        for (AppScanner.AppInfo a : AppScanner.userApps(this)) {
            if (a.pkg.contains("screen") || a.pkg.contains("recorder")
                    || a.pkg.contains("franco") || a.pkg.equals(getPackageName())) {
                android.widget.CheckBox cb = new android.widget.CheckBox(this);
                cb.setText(a.label + " (" + a.pkg + ")");
                cb.setTextColor(Ui.TXT);
                cb.setChecked(Prefs.str("whitelist", "").contains(a.pkg));
                cb.setOnCheckedChangeListener((b, on) -> {
                    String cur = Prefs.str("whitelist", "");
                    if (on) Prefs.put("whitelist", cur + a.pkg + ",");
                    else Prefs.put("whitelist", cur.replace(a.pkg + ",", ""));
                });
                wl.addView(cb);
            }
        }
        root.addView(wl);

        root.addView(Ui.label(this, "Deep Freeze"));
        LinearLayout fz = Ui.card(this);
        fz.addView(Ui.text(this,
                "Saat Gaming Mode aktif, semua app user non-whitelist akan di-suspend (pm suspend). "
                        + "Deactivate akan unsuspend semua.", Ui.DIM, 12));
        TextView frozen = Ui.text(this, "Frozen: " + Prefs.str("frozen_list", "(none)"),
                Ui.DIM, 11);
        frozen.setTypeface(Typeface.MONOSPACE);
        fz.addView(frozen);
        root.addView(fz);

        Button unfreeze = Ui.button(this, "Unsuspend All Now", Ui.CARD, Ui.TXT);
        unfreeze.setOnClickListener(v -> {
            for (String pkg : Prefs.str("frozen_list", "").split(",")) {
                if (!pkg.isEmpty()) Shell.execSync("pm unsuspend " + pkg);
            }
            Prefs.put("frozen_list", "");
            Ui.toast(this, "All apps unsuspended");
            recreate();
        });
        root.addView(unfreeze);

        setContentView(Ui.scroll(this, root));
    }
}
