package com.sxr.framemax.ui;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.sxr.framemax.core.FpsReader;
import com.sxr.framemax.core.Metrics;
import com.sxr.framemax.view.LineGraphView;

public class MetricsActivity extends Activity {
    private final Handler h = new Handler(Looper.getMainLooper());
    private LineGraphView gCpu, gRam, gFps, gFrame;
    private TextView tvCpu, tvRam, tvFps, tvFrame;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = Ui.col(this);
        root.addView(Ui.title(this, "Metrics"));

        gFps = addGraph(root, "FPS");
        tvFps = (TextView) ((LinearLayout) root.getChildAt(root.getChildCount() - 1)).getChildAt(1);
        gFrame = addGraph(root, "Frame Time (ms)");
        tvFrame = (TextView) ((LinearLayout) root.getChildAt(root.getChildCount() - 1)).getChildAt(1);
        gCpu = addGraph(root, "CPU %");
        tvCpu = (TextView) ((LinearLayout) root.getChildAt(root.getChildCount() - 1)).getChildAt(1);
        gRam = addGraph(root, "RAM %");
        tvRam = (TextView) ((LinearLayout) root.getChildAt(root.getChildCount() - 1)).getChildAt(1);

        setContentView(Ui.scroll(this, root));
    }

    private LineGraphView addGraph(LinearLayout root, String name) {
        LinearLayout card = Ui.card(this);
        card.addView(Ui.label(this, name));
        TextView val = Ui.text(this, "--", Ui.RED2, 22);
        val.setTypeface(null, android.graphics.Typeface.BOLD);
        card.addView(val);
        LineGraphView g = new LineGraphView(this);
        g.setMinimumHeight(Ui.dp(this, 90));
        card.addView(g);
        root.addView(card);
        return g;
    }

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            new Thread(() -> {
                float cpu = Metrics.cpuUsage();
                float ram = Metrics.ramPct(MetricsActivity.this);
                float fps = FpsReader.read();
                h.post(() -> {
                    tvCpu.setText(String.format("%.0f%%", cpu));
                    gCpu.push(cpu);
                    tvRam.setText(String.format("%.0f%%", ram));
                    gRam.push(ram);
                    if (fps > 0) {
                        tvFps.setText(String.valueOf(Math.round(fps)));
                        gFps.push(fps);
                        float ft = 1000f / fps;
                        tvFrame.setText(String.format("%.1f ms", ft));
                        gFrame.push(ft);
                    }
                });
                h.postDelayed(this, 1500);
            }).start();
        }
    };

    @Override
    protected void onResume() { super.onResume(); tick.run(); }
    @Override
    protected void onPause() { h.removeCallbacksAndMessages(null); }
}
