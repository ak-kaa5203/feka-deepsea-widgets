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

    /**
     * Liquid Specular (iOS 26 / HyperOS 4) with customizable rich color tint so
     * widgets can vary between Midnight Indigo, Forest Emerald, Obsidian Slate & Dusk!
     */
    static Bitmap newThemedCard(int w, int h, float radius,
                                int topCol, int midCol, int botCol,
                                int glowCol, int rimTopCol, int rimBotCol) {
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        float inset = 2.0f;
        RectF r = new RectF(inset, inset, w - inset, h - inset);
        float rr = Math.min(radius, Math.min(r.width(), r.height()) * 0.5f);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        // 1. Rich themed base fill
        p.setShader(new LinearGradient(
                0, 0, w * 0.35f, h,
                new int[]{topCol, midCol, botCol},
                new float[]{0f, 0.52f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRoundRect(r, rr, rr, p);

        // 2. Soft diagonal specular glow top-left
        float rad = Math.max(w, h) * 0.78f;
        p.setShader(new RadialGradient(
                w * 0.14f, h * 0.08f, rad * 0.75f,
                new int[]{glowCol, 0x00000000},
                new float[]{0f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRoundRect(r, rr, rr, p);

        // 3. Crisp outer Fresnel hairline rim
        p.setAlpha(255);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.6f);
        p.setShader(new LinearGradient(
                r.left, r.top, r.right, r.bottom,
                new int[]{rimTopCol, 0x22FFFFFF, 0x18FFFFFF, rimBotCol},
                new float[]{0f, 0.34f, 0.68f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRoundRect(r, rr, rr, p);

        return bmp;
    }

    static Bitmap newCardBitmap(int w, int h, float radius) {
        return newThemedCard(
                w, h, radius,
                0xC8142736, 0xD2081822, 0xDC05121B,
                0x36FFFFFF, 0xC8FFFFFF, 0x92EAF8FF);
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

        // IMPORTANT: reset alpha to 255 before Shader so trackColor's low alpha never dims the fill!
        p.setAlpha(255);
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
                p.setColor(0xF0F4FBFF);
                c.drawRoundRect(new RectF(x - 10f, cy - 4.5f, x + 10f, cy + 4.5f), 4.5f, 4.5f, p);
            } else {
                p.setColor(0x4EE2F1F5);
                c.drawCircle(x, cy, 4.5f, p);
            }
        }
    }

    static int clampAlpha(int c, int alpha) {
        return Color.argb(alpha, Color.red(c), Color.green(c), Color.blue(c));
    }
}
