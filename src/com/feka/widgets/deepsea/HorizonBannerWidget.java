package com.feka.widgets.deepsea;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.widget.RemoteViews;

public class HorizonBannerWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) {
            mgr.updateAppWidget(id, buildViews(ctx));
        }
    }

    private RemoteViews buildViews(Context ctx) {
        int W = 1040, H = 220;
        Bitmap bmp = GlassCardArt.newCardBitmap(W, H, 54f);
        Canvas c = new Canvas(bmp);

        // Clip inside rounded banner for ocean waves
        Path clip = new Path();
        clip.addRoundRect(4f, 4f, W - 4f, H - 4f, 52f, 52f, Path.Direction.CW);
        c.save();
        c.clipPath(clip);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        // Layered deep-sea horizon waves (mirrors the scenic banner above dock in ref!)
        Path w1 = new Path();
        w1.moveTo(0, 128);
        w1.cubicTo(220, 74, 460, 154, 700, 102);
        w1.cubicTo(860, 68, 960, 118, W, 94);
        w1.lineTo(W, H);
        w1.lineTo(0, H);
        w1.close();
        p.setShader(new LinearGradient(0, 80, 0, H, 0x880077B6, 0xAA021124, Shader.TileMode.CLAMP));
        c.drawPath(w1, p);

        Path w2 = new Path();
        w2.moveTo(0, 158);
        w2.cubicTo(280, 120, 560, 186, 820, 134);
        w2.cubicTo(940, 110, 1000, 142, W, 130);
        w2.lineTo(W, H);
        w2.lineTo(0, H);
        w2.close();
        p.setShader(new LinearGradient(0, 120, 0, H, 0xA000B4D8, 0xCC031428, Shader.TileMode.CLAMP));
        c.drawPath(w2, p);

        // Crisp faint moon/orb reflection
        p.setShader(null);
        p.setColor(0x55E0F7FF);
        c.drawCircle(860f, 66f, 22f, p);
        p.setColor(0x2890E0EF);
        c.drawCircle(860f, 66f, 44f, p);

        // Minimal editorial title on left
        p.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        p.setTextSize(38f);
        p.setLetterSpacing(0.14f);
        p.setColor(0xF0F0F9FF);
        c.drawText("DEEP SEA", 46f, 88f, p);

        p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        p.setTextSize(22f);
        p.setLetterSpacing(0.18f);
        p.setColor(0xB8BAE6FD);
        c.drawText("ABYSSAL HORIZON · 120HZ", 48f, 124f, p);

        c.restore();

        RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_canvas);
        rv.setImageViewBitmap(R.id.card_image, bmp);
        return rv;
    }
}
