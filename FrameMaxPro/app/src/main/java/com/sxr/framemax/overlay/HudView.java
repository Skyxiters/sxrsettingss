package com.sxr.framemax.overlay;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

public class HudView extends View {
    private String fps = "--", temp = "--", cpu = "--", ram = "--";
    private final Paint bg = new Paint();
    private final Paint border = new Paint();
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);

    public HudView(Context c) {
        super(c);
        text.setColor(0xFFFFFFFF);
        text.setTextSize(30f);
        text.setFakeBoldText(true);
    }

    public void refreshStyle(int bgColor, int alpha, int borderColor, int borderW) {
        bg.setColor(bgColor);
        bg.setAlpha(alpha);
        border.setColor(borderColor);
        border.setStrokeWidth(borderW);
        border.setStyle(Paint.Style.STROKE);
        invalidate();
    }

    public void update(String fps, String temp, String cpu, String ram) {
        this.fps = fps; this.temp = temp; this.cpu = cpu; this.ram = ram;
        postInvalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawPaint(bg);
        canvas.drawRect(0, 0, getWidth(), getHeight(), border);
        canvas.drawText("FPS " + fps, 14, 34, text);
        canvas.drawText(temp + "C  CPU " + cpu + "%", 14, 66, text);
        canvas.drawText("RAM " + ram, 14, 98, text);
    }
}
