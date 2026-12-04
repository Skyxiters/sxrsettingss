package com.sxr.framemax.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;

public class SwipeActionButton extends View {
    public interface OnSwipe {
        void onSwiped();
    }

    private final Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint knob = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private String label;
    private float knobX;
    private OnSwipe listener;
    private boolean done;

    public SwipeActionButton(Context c, String label) {
        super(c);
        this.label = label;
        bg.setColor(0xFF141418);
        knob.setColor(0xFFE50914);
        text.setColor(0xFFFFFFFF);
        text.setTextSize(38f);
        text.setTextAlign(Paint.Align.CENTER);
    }

    public void setLabel(String l) { label = l; invalidate(); }
    public void setOnSwipe(OnSwipe l) { listener = l; }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        knobX = h / 2f;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        float h = getHeight();
        float max = getWidth() - h / 2f - 8;
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                done = false;
                knobX = Math.max(h / 2f, Math.min(max, e.getX()));
                break;
            case MotionEvent.ACTION_MOVE:
                knobX = Math.max(h / 2f, Math.min(max, e.getX()));
                if (knobX >= max - 4 && !done) {
                    done = true;
                    if (listener != null) listener.onSwiped();
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                knobX = h / 2f;
                done = false;
                break;
        }
        invalidate();
        return true;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float h = getHeight(), w = getWidth();
        canvas.drawRoundRect(new RectF(0, 0, w, h), h / 2f, h / 2f, bg);
        text.setAlpha(140);
        canvas.drawText(label, w / 2f, h / 2f + text.getTextSize() / 3f, text);
        text.setAlpha(255);
        canvas.drawCircle(knobX, h / 2f, h / 2f - 10, knob);
    }
}
