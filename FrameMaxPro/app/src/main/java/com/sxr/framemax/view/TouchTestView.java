package com.sxr.framemax.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;

public class TouchTestView extends View {
    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trail = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float lastX = -1, lastY = -1;
    private float jitterSum, jitterN;
    private float deadzone = 9999;
    private float curX, curY;

    public TouchTestView(Context c) {
        super(c);
        dot.setColor(0xFFE50914);
        trail.setColor(0x66FF2A2A);
        trail.setStrokeWidth(6f);
    }

    public float jitterPx() { return jitterN == 0 ? 0 : jitterSum / jitterN; }
    public float deadzonePx() { return deadzone == 9999 ? 0 : deadzone; }
    public void reset() { jitterSum = 0; jitterN = 0; deadzone = 9999; invalidate(); }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        float x = e.getX(), y = e.getY();
        if (lastX >= 0) {
            float d = (float) Math.hypot(x - lastX, y - lastY);
            if (d < deadzone && d > 0.01f) deadzone = d;
            jitterSum += Math.abs(d - (jitterN == 0 ? d : jitterSum / jitterN));
            jitterN++;
            canvasLine = new float[]{lastX, lastY, x, y};
        } else {
            canvasLine = null;
        }
        lastX = x; lastY = y; curX = x; curY = y;
        invalidate();
        return true;
    }

    private float[] canvasLine;

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (canvasLine != null) canvas.drawLine(canvasLine[0], canvasLine[1], canvasLine[2], canvasLine[3], trail);
        canvas.drawCircle(curX, curY, 26, dot);
    }
}
