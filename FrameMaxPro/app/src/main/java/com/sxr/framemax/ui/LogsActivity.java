package com.sxr.framemax.ui;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import com.sxr.framemax.util.SessionLog;

public class LogsActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.col(this);
        root.addView(Ui.title(this, "Session Logs"));
        ListView lv = new ListView(this);
        lv.setDividerHeight(2);
        lv.setAdapter(new BaseAdapter() {
            @Override public int getCount() { return SessionLog.all().size(); }
            @Override public Object getItem(int i) { return SessionLog.all().get(i); }
            @Override public long getItemId(int i) { return i; }
            @Override
            public View getView(int i, View v, ViewGroup p) {
                SessionLog.Entry e = SessionLog.all().get(i);
                LinearLayout l = Ui.col(LogsActivity.this);
                l.setPadding(Ui.dp(LogsActivity.this, 6), 4, Ui.dp(LogsActivity.this, 6), 4);
                TextView head = Ui.text(LogsActivity.this, e.line(),
                        e.ok ? 0xFF00E676 : 0xFFFF5252, 12);
                head.setTypeface(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD);
                l.addView(head);
                if (!e.output.isEmpty()) {
                    TextView o = Ui.text(LogsActivity.this, e.output.replace("\n", "  |  "), Ui.DIM, 11);
                    o.setTypeface(android.graphics.Typeface.MONOSPACE);
                    l.addView(o);
                }
                return l;
            }
        });
        root.addView(lv, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
    }
}
