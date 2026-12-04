package com.sxr.framemax.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class Ui {
    public static final int BG = 0xFF0B0B0D;
    public static final int CARD = 0xFF141418;
    public static final int BORDER = 0xFF26262C;
    public static final int RED = 0xFFE50914;
    public static final int RED2 = 0xFFFF2A2A;
    public static final int TXT = 0xFFF5F5F5;
    public static final int DIM = 0xFF9A9AA5;

    public static ScrollView scroll(Context c, LinearLayout content) {
        ScrollView sv = new ScrollView(c);
        sv.setBackgroundColor(BG);
        sv.addView(content);
        return sv;
    }

    public static LinearLayout col(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(c, 16), dp(c, 16), dp(c, 16), dp(c, 32));
        return l;
    }

    public static TextView title(Context c, String s) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextColor(TXT);
        t.setTextSize(20);
        t.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.topMargin = dp(c, 8); p.bottomMargin = dp(c, 8);
        t.setLayoutParams(p);
        return t;
    }

    public static TextView label(Context c, String s) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextColor(DIM);
        t.setTextSize(13);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.topMargin = dp(c, 10); p.bottomMargin = dp(c, 4);
        t.setLayoutParams(p);
        return t;
    }

    public static LinearLayout card(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable d = new GradientDrawable();
        d.setColor(CARD);
        d.setStroke(dp(c, 1), BORDER);
        d.setCornerRadius(dp(c, 10));
        l.setBackground(d);
        l.setPadding(dp(c, 14), dp(c, 12), dp(c, 14), dp(c, 12));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(c, 6); p.bottomMargin = dp(c, 6);
        l.setLayoutParams(p);
        return l;
    }

    public static TextView text(Context c, String s, int color, float size) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(size);
        return t;
    }

    public static Button button(Context c, String s, int bgColor, int fgColor) {
        Button b = new Button(c);
        b.setText(s);
        b.setTextColor(fgColor);
        b.setAllCaps(false);
        b.setTextSize(14);
        GradientDrawable d = new GradientDrawable();
        d.setColor(bgColor);
        d.setStroke(dp(c, 1), BORDER);
        d.setCornerRadius(dp(c, 8));
        b.setBackground(d);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(c, 48));
        p.topMargin = dp(c, 8);
        b.setLayoutParams(p);
        return b;
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        return l;
    }

    public static LinearLayout.LayoutParams row(View v, float weight) {
        return new LinearLayout.LayoutParams(0, -2, weight);
    }

    public static void toast(Context c, String s) {
        Toast.makeText(c, s, Toast.LENGTH_SHORT).show();
    }

    public static int dp(Context c, int v) {
        return (int) (v * c.getResources().getDisplayMetrics().density);
    }
}
