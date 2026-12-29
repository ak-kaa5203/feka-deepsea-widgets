package com.feka.widgets.deepsea;

import android.app.ActivityManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Build;
import android.os.SystemClock;
import android.widget.RemoteViews;

import java.util.Locale;

/**
 * Inspired directly by user's Noctalia / Hyprland rice card (aka@aka5203):
 * Full-width 4x1 dark midnight-indigo landscape banner with diagonal violet waves,
 * subtle crescent-moon + owl silhouette watermark, and live munch system stats!
 */
public class NoctaliaFetchBannerWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) mgr.updateAppWidget(id, buildViews(ctx));
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        super.onReceive(ctx, intent);
        String act = intent.getAction();
        if (Intent.ACTION_POWER_CONNECTED.equals(act) || Intent.ACTION_POWER_DISCONNECTED.equals(act)) {
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            onUpdate(ctx, mgr, mgr.getAppWidgetIds(new ComponentName(ctx, NoctaliaFetchBannerWidget.class)));
        }
    }

    private RemoteViews buildViews(Context ctx) {
        int W = 1040, H = 248;
        float rad = 46f;
        Bitmap bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        RectF card = new RectF(2f, 2f, W - 2f, H - 2f);

        Path clip = new Path();
        clip.addRoundRect(card, rad, rad, Path.Direction.CW);
        int save = c.save();
        c.clipPath(clip);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        // 1. Deep Noctalia midnight-obsidian -> indigo gradient
        p.setShader(new LinearGradient(
                0f, 0f, W, H,
                new int[]{0xEE0F0E16, 0xF015162B, 0xF21A1F46},
                new float[]{0f, 0.56f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRect(card, p);

        // 2. Subtle flowing Hyprland ribbon wave on right side
        p.setShader(new LinearGradient(
                W * 0.55f, 0f, W, H,
                new int[]{0x001E2558, 0x663B438E, 0x88212D6E},
                new float[]{0f, 0.55f, 1f},
                Shader.TileMode.CLAMP));
        Path wave = new Path();
        wave.moveTo(W * 0.56f, H);
        wave.cubicTo(W * 0.68f, H * 0.62f, W * 0.80f, H * 0.12f, W, H * 0.04f);
        wave.lineTo(W, H);
        wave.close();
        c.drawPath(wave, p);

        // Delicate glowing arc accent along the wave edge
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.4f);
        p.setColor(0x55A5B4FC);
        Path arc = new Path();
        arc.moveTo(W * 0.56f, H);
        arc.cubicTo(W * 0.68f, H * 0.62f, W * 0.80f, H * 0.12f, W, H * 0.04f);
        c.drawPath(arc, p);

        // Soft ambient top-left violet bloom
        p.setStyle(Paint.Style.FILL);
        p.setShader(new RadialGradient(
                W * 0.20f, H * 0.18f, H * 1.4f,
                new int[]{0x26818CF8, 0x00000000},
                new float[]{0f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRect(card, p);

        // 3. Subtle watermark crescent moon on right-center (nod to user's Noctalia emblem!)
        p.setShader(null);
        p.setColor(0x28E2D89B);
        c.drawCircle(W * 0.72f, H * 0.50f, 76f, p);
        p.setColor(0xF015162B);
        c.drawCircle(W * 0.705f, H * 0.44f, 62f, p);

        // Subtle glowing dot inside moon (minimal owl eye nod)
        p.setColor(0x45A5B4FC);
        c.drawCircle(W * 0.735f, H * 0.53f, 8f, p);

        // 4. Live system stats (munch + feka kernel + uptime + battery)
        long upMin = SystemClock.elapsedRealtime() / 60000L;
        String upStr = (upMin / 60) + " hours " + (upMin % 60) + " min";
        int[] bat = SmartStackWidget.readBattery(ctx);
        ActivityManager am = (ActivityManager) ctx.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        if (am != null) am.getMemoryInfo(mi);
        float usedGb = (mi.totalMem - mi.availMem) / (1024f * 1024f * 1024f);
        float totGb = mi.totalMem / (1024f * 1024f * 1024f);
        String kver = System.getProperty("os.version", "4.19-feka");
        if (kver.length() > 16) kver = kver.substring(0, 16);

        p.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        p.setTextSize(42f);
        p.setColor(0xFFF4F6FF);
        c.drawText("aka", 52f, 72f, p);

        p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        p.setTextSize(23f);
        p.setColor(0xB8C7D2FE);
        c.drawText("aka@munch  ·  " + bat[0] + "% (" + String.format(Locale.US, "%.1f°C", bat[1] / 10f) + ")", 52f, 112f, p);

        p.setTextSize(21f);
        p.setColor(0xB0CBD5E1);
        c.drawText("Uptime – " + upStr, 52f, 148f, p);
        c.drawText("LineageOS 23.2 · " + kver, 52f, 180f, p);
        c.drawText(String.format(Locale.US, "RAM %.1f / %.1f GB · 120Hz", usedGb, totGb), 52f, 212f, p);

        c.restoreToCount(save);

        // Crisp lavender-tinted outer hairline border (matches Noctalia screenshot!)
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.6f);
        p.setShader(new LinearGradient(
                0f, 0f, W, H,
                new int[]{0x99C4B5FD, 0x38818CF8, 0x26FFFFFF, 0x66A5B4FC},
                new float[]{0f, 0.35f, 0.7f, 1f},
                Shader.TileMode.CLAMP));
        c.drawRoundRect(card, rad, rad, p);

        RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_canvas);
        rv.setImageViewBitmap(R.id.card_image, bmp);

        // Tap refreshes live uptime/RAM immediately
        Intent upd = new Intent(ctx, NoctaliaFetchBannerWidget.class);
        upd.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
        upd.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS,
                AppWidgetManager.getInstance(ctx).getAppWidgetIds(new ComponentName(ctx, NoctaliaFetchBannerWidget.class)));
        rv.setOnClickPendingIntent(R.id.card_image, PendingIntent.getBroadcast(
                ctx, 77, upd, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        return rv;
    }
}
