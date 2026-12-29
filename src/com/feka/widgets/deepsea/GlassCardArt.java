package com.feka.widgets.deepsea;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

final class GlassCardArt {

    static Bitmap newCardBitmap(int w, int h, float radius) {
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        RectF r = new RectF(2f, 2f, w - 2f, h - 2f);

        // Deep Sea translucent liquid glass fill
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(
                0, 0, w, h,
                new int[]{0xC8082038, 0xB8041224, 0xC8061C34},
                new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRoundRect(r, radius, radius, p);

        // Soft upper-left liquid glow orb inside card
        p.setShader(new RadialGradient(
                w * 0.22f, h * 0.14f, w * 0.72f,
                new int[]{0x3838BDF8, 0x00000000},
                new float[]{0f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRoundRect(r, radius, radius, p);

        // Subtle lower-right bioluminescent teal glow
        p.setShader(new RadialGradient(
                w * 0.85f, h * 0.88f, w * 0.65f,
                new int[]{0x2800B4D8, 0x00000000},
                new float[]{0f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRoundRect(r, radius, radius, p);

        // Crisp Fresnel glass border
        p.setShader(new LinearGradient(
                0, 0, w, h,
                new int[]{0x78BAE6FD, 0x2690E0EF, 0x5538BDF8},
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP));
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(3.2f);
        c.drawRoundRect(r, radius, radius, p);

        return bmp;
    }

    static void drawRing(Canvas c, float cx, float cy, float radius, float stroke,
                         float pct, int trackColor, int arcColor) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(stroke);

        RectF oval = new RectF(cx - radius, cy - radius, cx + radius, cy + radius);
        p.setColor(trackColor);
        c.drawArc(oval, 0, 360, false, p);

        p.setColor(arcColor);
        float sweep = Math.max(4f, Math.min(100f, pct) * 3.6f);
        c.drawArc(oval, -90, sweep, false, p);
    }

    static void drawPillBar(Canvas c, float x, float y, float w, float h,
                            float pct, int trackColor, int fillStart, int fillEnd) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float r = h * 0.5f;
        p.setColor(trackColor);
        c.drawRoundRect(new RectF(x, y, x + w, y + h), r, r, p);

        float fw = Math.max(h, w * Math.max(0f, Math.min(1f, pct / 100f)));
        p.setShader(new LinearGradient(x, y, x + fw, y, fillStart, fillEnd, Shader.TileMode.CLAMP));
        c.drawRoundRect(new RectF(x, y, x + fw, y + h), r, r, p);
    }

    static int clampAlpha(int c, int alpha) {
        return Color.argb(alpha, Color.red(c), Color.green(c), Color.blue(c));
    }
}
