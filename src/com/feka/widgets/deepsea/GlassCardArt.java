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
     * Liquid Specular (iOS 26 / HyperOS 4):
     *   - Ultra-clear low-tint dark glass body so wallpaper & bokeh show through vibrantly
     *   - Subtle diagonal top-left sheen + soft bottom-right bounce bloom
     *   - Crisp DOUBLE Fresnel specular rim (sharp outer highlight + soft inner refraction bevel)
     */
    static Bitmap newCardBitmap(int w, int h, float radius) {
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        float inset = 2.0f;
        RectF r = new RectF(inset, inset, w - inset, h - inset);
        float rr = Math.min(radius, Math.min(r.width(), r.height()) * 0.5f);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        // 1. Low-tint Liquid Specular glass body
        p.setShader(new LinearGradient(
                0, 0, w * 0.3f, h,
                new int[]{0x5C193342, 0x6E071822, 0x7A05121B},
                new float[]{0f, 0.52f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRoundRect(r, rr, rr, p);

        // 2. Diagonal top-left specular crescent (iOS 26 liquid light refraction)
        float rad = Math.max(w, h) * 0.76f;
        p.setShader(new RadialGradient(
                w * 0.14f, h * 0.06f, rad * 0.80f,
                new int[]{0x42FFFFFF, 0x0CFFFFFF, 0x00FFFFFF},
                new float[]{0f, 0.42f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRoundRect(r, rr, rr, p);

        // 3. Soft bottom-right bounce bloom
        p.setShader(new RadialGradient(
                w * 0.86f, h * 0.94f, rad * 0.72f,
                new int[]{0x32DCECF2, 0x00DCECF2},
                new float[]{0f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRoundRect(r, rr, rr, p);

        // 4. Inner soft refraction bevel (double-rim depth!)
        float innerIn = inset + 3.4f;
        RectF ir = new RectF(innerIn, innerIn, w - innerIn, h - innerIn);
        float irr = Math.max(4f, rr - 3.4f);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.0f);
        p.setShader(new LinearGradient(
                ir.left, ir.top, ir.right, ir.bottom,
                new int[]{0x42FFFFFF, 0x08FFFFFF, 0x06FFFFFF, 0x32DCF2FA},
                new float[]{0f, 0.36f, 0.68f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRoundRect(ir, irr, irr, p);

        // 5. Crisp outer Fresnel specular rim (brightest top-left & bottom-right)
        p.setStrokeWidth(2.8f);
        p.setShader(new LinearGradient(
                r.left, r.top, r.right, r.bottom,
                new int[]{0xCEFFFFFF, 0x26FFFFFF, 0x1CFFFFFF, 0xA4EAF8FF},
                new float[]{0f, 0.32f, 0.68f, 1f},
                Shader.TileMode.CLAMP));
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
