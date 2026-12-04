package com.sxr.framemax.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

public class LineGraphView extends View {
    private final float[] data = new float[60];
    private int count = 0;
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint grid = new Paint();
    private final Paint fill = new Paint();
    private float maxVal = 100f;
    private int color = 0xFFE50914;

    public LineGraphView(Context c) {
        super(c);
        grid.setColor(0xFF26262C);
        grid.setStrokeWidth(1);
        fill.setColor(0x33E50914);
        line.setStrokeWidth(3f);
        line.setStyle(Paint.Style.STROKE);
    }

    public void setColor(int c) { color = c; line.setColor(c); fill.setColor((c & 0x00FFFFFF) | 0x33000000); }

    public void setMax(float m) { maxVal = m; }

    public void push(float v) {
        System.arraycopy(data, 1, data, 0, data.length - 1);
        data[data.length - 1] = v;
        if (count < data.length) count++;
        postInvalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth(), h = getHeight();
        for (int i = 1; i < 4; i++) canvas.drawLine(0, h * i / 4f, w, h * i / 4f, grid);
        if (count < 2) return;
        Path path = new Path();
        float step = w / (float) (data.length - 1);
        int start = data.length - count;
        path.moveTo(0, h);
        for (int i = start; i < data.length; i++) {
            float x = (i - start) * step;
            float y = h - Math.min(1f, Math.abs(data[i]) / maxVal) * (h - 8);
            if (i == start) path.lineTo(x, y);
            else path.lineTo(x, y);
        }
        path.lineTo((count - 1) * step, h);
        path.close();
        canvas.drawPath(path, fill);
        Path stroke = new Path();
        for (int i = start; i < data.length; i++) {
            float x = (i - start) * step;
            float y = h - Math.min(1f, Math.abs(data[i]) / maxVal) * (h - 8);
            if (i == start) stroke.moveTo(x, y);
            else stroke.lineTo(x, y);
        }
        canvas.drawPath(stroke, line);
    }
}
