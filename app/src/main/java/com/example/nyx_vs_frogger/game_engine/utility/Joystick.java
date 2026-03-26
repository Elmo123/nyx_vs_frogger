package com.example.nyx_vs_frogger.game_engine.utility;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.MotionEvent;

public class Joystick {

    private float centerX, centerY;
    private float baseRadius, knobRadius;

    private float knobX, knobY;
    private boolean active = false;

    private int activePointerId = -1;   // <--- IMPORTANT

    public float dx = 0;
    public float dy = 0;
    public boolean visible = false;

    private Paint basePaint = new Paint();
    private Paint knobPaint = new Paint();

    public Joystick(float x, float y, float baseR, float knobR, boolean visible) {
        centerX = x;
        centerY = y;
        baseRadius = baseR;
        knobRadius = knobR;

        knobX = x;
        knobY = y;

        basePaint.setColor(Color.GRAY);
        basePaint.setAlpha(120);

        knobPaint.setColor(Color.WHITE);
        knobPaint.setAlpha(180);

        this.visible = visible;
    }

    public void setPosition(int x, int y) {
        centerX = x;
        centerY = y;

        knobX = x;
        knobY = y;

        visible = true;
    }

    public void draw(Canvas canvas) {
        if (visible) {
            canvas.drawCircle(centerX, centerY, baseRadius, basePaint);
            canvas.drawCircle(knobX, knobY, knobRadius, knobPaint);
        }
    }

    public void onTouch(MotionEvent event) {

        int action = event.getActionMasked();
        int index = event.getActionIndex();
        int pointerId = event.getPointerId(index);

        float x = event.getX(index);
        float y = event.getY(index);

        switch (action) {

            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:

                // Only activate joystick if THIS pointer is inside it
                if (!active && distance(x, y, centerX, centerY) < baseRadius) {
                    active = true;
                    activePointerId = pointerId;
                }
                break;

            case MotionEvent.ACTION_MOVE:

                if (active) {
                    // Find the pointer that controls the joystick
                    int pIndex = event.findPointerIndex(activePointerId);
                    if (pIndex == -1) break;

                    float px = event.getX(pIndex);
                    float py = event.getY(pIndex);

                    float dxRaw = px - centerX;
                    float dyRaw = py - centerY;

                    float dist = (float) Math.sqrt(dxRaw * dxRaw + dyRaw * dyRaw);

                    if (dist < baseRadius) {
                        knobX = px;
                        knobY = py;
                    } else {
                        knobX = centerX + (dxRaw / dist) * baseRadius;
                        knobY = centerY + (dyRaw / dist) * baseRadius;
                    }

                    dx = (knobX - centerX) / baseRadius;
                    dy = (knobY - centerY) / baseRadius;
                }
                break;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:

                // If the pointer that controlled joystick is lifted
                if (pointerId == activePointerId) {
                    active = false;
                    activePointerId = -1;

                    knobX = centerX;
                    knobY = centerY;
                    dx = dy = 0;
                }
                break;
        }
    }

    private float distance(float x1, float y1, float x2, float y2) {
        float dx = x1 - x2;
        float dy = y1 - y2;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }
}