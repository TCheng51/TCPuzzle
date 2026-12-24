package com.example.tcpuzzle;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/**
 * Custom View that renders a single rotatable pipe/wire tile for Level 5: Circuit Connect.
 */
public class CircuitTileView extends View {

    private int mask;
    private boolean energized;
    private boolean isSource;
    private boolean isSink;

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wireGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wirePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wireCorePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint badgeStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint symbolPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF cardRect = new RectF();

    public CircuitTileView(Context context) {
        super(context);
        borderPaint.setStyle(Paint.Style.STROKE);
        wireGlowPaint.setStyle(Paint.Style.STROKE);
        wireGlowPaint.setStrokeCap(Paint.Cap.ROUND);
        wirePaint.setStyle(Paint.Style.STROKE);
        wirePaint.setStrokeCap(Paint.Cap.ROUND);
        wireCorePaint.setStyle(Paint.Style.STROKE);
        wireCorePaint.setStrokeCap(Paint.Cap.ROUND);
        badgeStrokePaint.setStyle(Paint.Style.STROKE);
        symbolPaint.setTextAlign(Paint.Align.CENTER);
        symbolPaint.setFakeBoldText(true);
        setClickable(true);
        setFocusable(true);
    }

    public void setTileState(int mask, boolean energized, boolean isSource, boolean isSink) {
        this.mask = mask;
        this.energized = energized;
        this.isSource = isSource;
        this.isSink = isSink;
        invalidate();
    }

    @Override
    protected void onDraw(@androidx.annotation.NonNull Canvas canvas) {
        super.onDraw(canvas);

        float w = getWidth();
        float h = getHeight();
        float size = Math.min(w, h);
        float cx = w / 2f;
        float cy = h / 2f;
        float density = getResources().getDisplayMetrics().density;
        float cornerRadius = 10f * density;
        float pad = 1.5f * density;

        cardRect.set(pad, pad, w - pad, h - pad);

        // Tile background
        if (isSource) {
            bgPaint.setColor(Color.parseColor("#E8F5E9"));
            borderPaint.setColor(Color.parseColor("#2E7D32"));
            borderPaint.setStrokeWidth(2.5f * density);
        } else if (isSink) {
            bgPaint.setColor(energized ? Color.parseColor("#FFF8E1") : Color.parseColor("#ECEFF1"));
            borderPaint.setColor(energized ? Color.parseColor("#F57F17") : Color.parseColor("#78909C"));
            borderPaint.setStrokeWidth(2.5f * density);
        } else {
            bgPaint.setColor(energized ? Color.parseColor("#FFFDE7") : Color.parseColor("#F5F2EE"));
            borderPaint.setColor(energized ? Color.parseColor("#FFB300") : Color.parseColor("#BCAAA4"));
            borderPaint.setStrokeWidth(1.5f * density);
        }

        canvas.drawRoundRect(cardRect, cornerRadius, cornerRadius, bgPaint);
        canvas.drawRoundRect(cardRect, cornerRadius, cornerRadius, borderPaint);

        // Draw wire arms based on 4-bit direction mask
        float wireWidth = size * 0.22f;
        wireGlowPaint.setStrokeWidth(wireWidth * 1.45f);
        wireGlowPaint.setColor(Color.parseColor("#66FFB300"));
        wirePaint.setStrokeWidth(wireWidth);
        wirePaint.setColor(energized ? Color.parseColor("#F57F17") : Color.parseColor("#6D5D53"));
        wireCorePaint.setStrokeWidth(wireWidth * 0.45f);
        wireCorePaint.setColor(energized ? Color.parseColor("#FFF176") : Color.parseColor("#8D7B71"));

        drawMaskArms(canvas, cx, cy, w, h, wireGlowPaint, energized);
        drawMaskArms(canvas, cx, cy, w, h, wirePaint, true);
        drawMaskArms(canvas, cx, cy, w, h, wireCorePaint, true);

        // Center hub
        float hubRadius = wireWidth * 0.62f;
        badgePaint.setColor(energized ? Color.parseColor("#F57F17") : Color.parseColor("#5D4037"));
        canvas.drawCircle(cx, cy, hubRadius, badgePaint);
        badgePaint.setColor(energized ? Color.parseColor("#FFF176") : Color.parseColor("#8D7B71"));
        canvas.drawCircle(cx, cy, hubRadius * 0.5f, badgePaint);

        // Source / Sink badge
        if (isSource) {
            float r = size * 0.29f;
            badgePaint.setColor(Color.parseColor("#2E7D32"));
            canvas.drawCircle(cx, cy, r, badgePaint);
            badgeStrokePaint.setColor(Color.parseColor("#FFF176"));
            badgeStrokePaint.setStrokeWidth(2.5f * density);
            canvas.drawCircle(cx, cy, r, badgeStrokePaint);

            symbolPaint.setColor(Color.parseColor("#FFF176"));
            symbolPaint.setTextSize(r * 1.25f);
            float baseline = cy - (symbolPaint.descent() + symbolPaint.ascent()) / 2f;
            canvas.drawText("⚡", cx, baseline, symbolPaint);
        } else if (isSink) {
            float r = size * 0.29f;
            if (energized) {
                badgePaint.setColor(Color.parseColor("#55FFB300"));
                canvas.drawCircle(cx, cy, r * 1.28f, badgePaint);
            }
            badgePaint.setColor(energized ? Color.parseColor("#FFF176") : Color.parseColor("#CFD8DC"));
            canvas.drawCircle(cx, cy, r, badgePaint);
            badgeStrokePaint.setColor(energized ? Color.parseColor("#F57F17") : Color.parseColor("#546E7A"));
            badgeStrokePaint.setStrokeWidth(2.5f * density);
            canvas.drawCircle(cx, cy, r, badgeStrokePaint);

            symbolPaint.setColor(energized ? Color.parseColor("#E65100") : Color.parseColor("#455A64"));
            symbolPaint.setTextSize(r * 1.15f);
            float baseline = cy - (symbolPaint.descent() + symbolPaint.ascent()) / 2f;
            canvas.drawText("●", cx, baseline, symbolPaint);
        }
    }

    private void drawMaskArms(Canvas canvas, float cx, float cy, float w, float h, Paint paint, boolean draw) {
        if (!draw) {
            return;
        }
        if ((mask & CircuitConnectState.UP) != 0) {
            canvas.drawLine(cx, cy, cx, 0f, paint);
        }
        if ((mask & CircuitConnectState.RIGHT) != 0) {
            canvas.drawLine(cx, cy, w, cy, paint);
        }
        if ((mask & CircuitConnectState.DOWN) != 0) {
            canvas.drawLine(cx, cy, cx, h, paint);
        }
        if ((mask & CircuitConnectState.LEFT) != 0) {
            canvas.drawLine(cx, cy, 0f, cy, paint);
        }
    }
}
