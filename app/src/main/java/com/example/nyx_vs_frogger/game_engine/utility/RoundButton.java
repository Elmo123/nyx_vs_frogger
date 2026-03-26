package com.example.nyx_vs_frogger.game_engine.utility;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;

public class RoundButton {

    private float x, y, radius;
    private String label;
    private Paint paintFill, paintText;
    private boolean isPressed = false;

    public interface ButtonListener {
        void onPress();
    }

    private ButtonListener listener;

    public RoundButton(float x, float y, float radius, String label, ButtonListener listener) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.label = label;
        this.listener = listener;

        paintFill = new Paint();
        paintFill.setColor(Color.argb(180, 255, 255, 255));
        paintFill.setStyle(Paint.Style.FILL);
        paintFill.setAntiAlias(true);

        paintText = new Paint();
        paintText.setColor(Color.BLACK);
        paintText.setTextSize(radius * 0.9f);
        paintText.setTextAlign(Paint.Align.CENTER);
        paintText.setAntiAlias(true);
    }

    public void draw(Canvas canvas) {
        canvas.drawCircle(x, y, radius, paintFill);

        // Draw label centered
        Paint.FontMetrics fm = paintText.getFontMetrics();
        float textY = y - (fm.ascent + fm.descent) / 2;
        canvas.drawText(label, x, textY, paintText);
    }

    public boolean onTouch(MotionEvent event) {

        int action = event.getActionMasked();
        int index = event.getActionIndex();

        float tx = event.getX(index);
        float ty = event.getY(index);

        float dx = tx - x;
        float dy = ty - y;
        boolean inside = dx * dx + dy * dy <= radius * radius;

        switch (action) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                if (inside) {
                    isPressed = true;
                    if (listener != null) listener.onPress();
                    return true;
                }
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
            case MotionEvent.ACTION_CANCEL:
                isPressed = false;
                break;
        }
        return false;
    }
}