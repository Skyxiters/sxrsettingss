package com.sxr.framemax.ui;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.sxr.framemax.shizuku.ShizukuManager;
import com.sxr.framemax.util.Prefs;

public class MainActivity extends Activity {

    private static final int ORANGE = 0xFFFF8C1A;
    private static final int BG = 0xFF0A0A0C;
    private static final int TAB_IDLE = 0xFF8E8E96;

    private FrameLayout content;
    private TextView tabDashboard, tabTools, tabInfo;
    private View dashIndicator, toolsIndicator, infoIndicator;
    private DashboardView dashboardView;
    private ToolsView toolsView;
    private InfoView infoView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String crash = Prefs.str("last_crash", "");
        if (!crash.isEmpty()) {
            String shortCrash = crash.length() > 220 ? crash.substring(0, 220) : crash;
            Ui.toast(this, "Last crash: " + shortCrash.replace('\n', ' '));
            Prefs.put("last_crash", "");
        }
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            requestPermissions(com.sxr.framemax.permission.Permissions.notifPerm(), 10);
        }
        rikka.shizuku.Shizuku.addRequestPermissionResultListener((req, result) ->
                ShizukuManager.get().onPermissionResult(result == 0));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setPadding(Ui.dp(this, 8), Ui.dp(this, 6), Ui.dp(this, 8), 0);
        tabs.setBackgroundColor(0xFF101014);

        tabDashboard = tab("DASHBOARD");
        tabTools = tab("TOOLS");
        tabInfo = tab("INFO");
        dashIndicator = indicator();
        toolsIndicator = indicator();
        infoIndicator = indicator();

        tabs.addView(tabColumn(tabDashboard, dashIndicator), weight());
        tabs.addView(tabColumn(tabTools, toolsIndicator), weight());
        tabs.addView(tabColumn(tabInfo, infoIndicator), weight());
        root.addView(tabs);

        View line = new View(this);
        line.setBackgroundColor(0xFF1C1C22);
        root.addView(line, new LinearLayout.LayoutParams(-1, Ui.dp(this, 1)));

        content = new FrameLayout(this);
        content.setBackgroundColor(BG);
        root.addView(content, new LinearLayout.LayoutParams(-1, 0, 1f));

        dashboardView = new DashboardView(this);
        toolsView = new ToolsView(this);
        infoView = new InfoView(this);

        tabDashboard.setOnClickListener(v -> show(0));
        tabTools.setOnClickListener(v -> show(1));
        tabInfo.setOnClickListener(v -> show(2));

        setContentView(root);
        show(0);
    }

    private LinearLayout tabColumn(TextView label, View indicator) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER);
        col.setPadding(0, Ui.dp(this, 8), 0, 0);
        col.addView(label, new LinearLayout.LayoutParams(-2, -2));
        LinearLayout indWrap = new LinearLayout(this);
        indWrap.setPadding(0, Ui.dp(this, 6), 0, 0);
        indWrap.addView(indicator, new LinearLayout.LayoutParams(Ui.dp(this, 28), Ui.dp(this, 3)));
        col.addView(indWrap);
        return col;
    }

    private TextView tab(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(13);
        t.setTypeface(null, Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        t.setPadding(Ui.dp(this, 12), 0, Ui.dp(this, 12), 0);
        return t;
    }

    private View indicator() {
        View v = new View(this);
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(Ui.dp(this, 2));
        d.setColor(0x00000000);
        v.setBackground(d);
        return v;
    }

    private void show(int which) {
        content.removeAllViews();
        View v = which == 0 ? dashboardView : which == 1 ? toolsView : infoView;
        content.addView(v, new FrameLayout.LayoutParams(-1, -1));

        tabDashboard.setTextColor(which == 0 ? ORANGE : TAB_IDLE);
        tabTools.setTextColor(which == 1 ? ORANGE : TAB_IDLE);
        tabInfo.setTextColor(which == 2 ? ORANGE : TAB_IDLE);
        ((GradientDrawable) dashIndicator.getBackground()).setColor(which == 0 ? ORANGE : 0x00000000);
        ((GradientDrawable) toolsIndicator.getBackground()).setColor(which == 1 ? ORANGE : 0x00000000);
        ((GradientDrawable) infoIndicator.getBackground()).setColor(which == 2 ? ORANGE : 0x00000000);
    }

    private LinearLayout.LayoutParams weight() {
        return new LinearLayout.LayoutParams(0, -2, 1f);
    }
}
