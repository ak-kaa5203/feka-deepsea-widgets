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

    /** Rustify Deep Sea Soft Light Glass surface matching user's exact reference palette */
    static Bitmap newCardBitmap(int w, int h, float radius) {
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        float inset = 2.0f;
        RectF r = new RectF(inset, inset, w - inset, h - inset);
        float rr = Math.min(radius, Math.min(r.width(), r.height()) * 0.5f);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        // 1. Muted deep ocean teal translucent glass body (Rustify palette)
        p.setShader(new LinearGradient(
                0, 0, 0, h,
                new int[]{0xC81E3B4A, 0xD2081F2B, 0xDC05151E},
                new float[]{0f, 0.54f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRoundRect(r, rr, rr, p);

        // 2. Cloudy inner frosted white sheen along top & bottom edges (< | > pill ref)
        p.setShader(new LinearGradient(
                0, 0, 0, h,
                new int[]{0x2EFFFFFF, 0x05FFFFFF, 0x04FFFFFF, 0x24E2F1F5},
                new float[]{0f, 0.25f, 0.74f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRoundRect(r, rr, rr, p);

        // 3. Soft upper-left Soft Light sheen bloom
        float rad = Math.max(w, h) * 0.68f;
        p.setShader(new RadialGradient(
                w * 0.16f, h * 0.10f, rad * 0.78f,
                new int[]{0x24FFFFFF, 0x00FFFFFF},
                new float[]{0f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRoundRect(r, rr, rr, p);

        // 4. Gentle bottom-center frosted bloom
        p.setShader(new RadialGradient(
                w * 0.52f, h * 0.98f, rad * 0.85f,
                new int[]{0x28DCECF2, 0x00DCECF2},
                new float[]{0f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRoundRect(r, rr, rr, p);

        // 5. Delicate translucent white specular edge rim
        p.setShader(new LinearGradient(
                r.left, r.top, r.right, r.bottom,
                new int[]{0x7AFFFFFF, 0x22FFFFFF, 0x1AFFFFFF, 0x5EE2F1F5},
                new float[]{0f, 0.34f, 0.68f, 1f},
                Shader.TileMode.CLAMP));
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(3.0f);
        c.drawRoundRect(r, rr, rr, p);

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

    static void drawStackDots(Canvas c, float cx, float cy, int active, int count) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        float spacing = 22f;
        float startX = cx - (count - 1) * spacing * 0.5f;
        for (int i = 0; i < count; i++) {
            float x = startX + i * spacing;
            if (i == active) {
                p.setColor(0xE8F0F9FF);
                c.drawRoundRect(new RectF(x - 10f, cy - 4.5f, x + 10f, cy + 4.5f), 4.5f, 4.5f, p);
            } else {
                p.setColor(0x48E2F1F5);
                c.drawCircle(x, cy, 4.5f, p);
            }
        }
    }

    static int clampAlpha(int c, int alpha) {
        return Color.argb(alpha, Color.red(c), Color.green(c), Color.blue(c));
    }
}
