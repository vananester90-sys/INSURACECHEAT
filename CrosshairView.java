package com.example.phantomstyle;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.View;

public class CrosshairView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int style = 1, color = Color.RED;
    private float size = 20, thick = 4;

    public CrosshairView(Context c) {
        super(c);
    }

    public void configure(int style, int color, float sizePx, float thickPx) {
        this.style = style;
        this.color = color;
        this.size = sizePx;
        this.thick = thickPx;
        invalidate();
    }

    private void shape(Canvas c, float cx, float cy, boolean outline, int col) {
        float extra = outline ? thick : 0f;
        p.setColor(col);
        p.setStrokeWidth(thick + extra);
        p.setStrokeCap(Paint.Cap.SQUARE);
        switch (style) {
            case 0:
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(cx, cy, thick * 1.5f + extra / 2f, p);
                break;
            case 1:
                p.setStyle(Paint.Style.STROKE);
                c.drawLine(cx - size, cy, cx + size, cy, p);
                c.drawLine(cx, cy - size, cx, cy + size, p);
                break;
            case 2: {
                p.setStyle(Paint.Style.STROKE);
                float g = size / 3f;
                c.drawLine(cx - size, cy, cx - g, cy, p);
                c.drawLine(cx + g, cy, cx + size, cy, p);
                c.drawLine(cx, cy - size, cx, cy - g, p);
                c.drawLine(cx, cy + g, cx, cy + size, p);
                break;
            }
            case 3:
                p.setStyle(Paint.Style.STROKE);
                c.drawCircle(cx, cy, size, p);
                break;
            default:
                p.setStyle(Paint.Style.STROKE);
                c.drawCircle(cx, cy, size, p);
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(cx, cy, thick * 1.2f + extra / 2f, p);
                break;
        }
    }

    @Override protected void onDraw(Canvas c) {
        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        shape(c, cx, cy, true, Color.BLACK);
        shape(c, cx, cy, false, color);
    }
}
