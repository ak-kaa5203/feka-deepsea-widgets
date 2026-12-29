package com.feka.widgets.deepsea;

import android.app.ActivityManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.BatteryManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.widget.RemoteViews;

import java.util.Locale;

public class SystemStatsWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) {
            mgr.updateAppWidget(id, buildViews(ctx));
        }
    }

    private RemoteViews buildViews(Context ctx) {
        int W = 520, H = 520;
        Bitmap bmp = GlassCardArt.newCardBitmap(W, H, 68f);
        Canvas c = new Canvas(bmp);

        // RAM
        ActivityManager am = (ActivityManager) ctx.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        if (am != null) am.getMemoryInfo(mi);
        float usedGb = (mi.totalMem - mi.availMem) / (1024f * 1024f * 1024f);
        float totalGb = Math.max(1f, mi.totalMem / (1024f * 1024f * 1024f));
        float ramPct = (usedGb / totalGb) * 100f;

        // Battery temp
        Intent bi = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int tempTenths = bi != null ? bi.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) : 0;
        int voltMv = bi != null ? bi.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) : 0;
        float tempC = tempTenths / 10f;
        float tempPct = Math.max(0f, Math.min(100f, ((tempC - 20f) / 30f) * 100f));

        // Wi-Fi link
        String wifiTxt = "Wi-Fi OFF";
        int rssiPct = 0;
        try {
            WifiManager wm = (WifiManager) ctx.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (wm != null && wm.isWifiEnabled()) {
                WifiInfo wi = wm.getConnectionInfo();
                if (wi != null && wi.getLinkSpeed() > 0) {
                    wifiTxt = wi.getLinkSpeed() + " Mbps";
                    rssiPct = WifiManager.calculateSignalLevel(wi.getRssi(), 100);
                } else {
                    wifiTxt = "Idle";
                }
            }
        } catch (Throwable ignored) {}

        // Uptime
        long upMin = SystemClock.elapsedRealtime() / 60000L;
        String upStr = (upMin / 60) + "h " + (upMin % 60) + "m";

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        // Header
        p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        p.setTextSize(26f);
        p.setLetterSpacing(0.12f);
        p.setColor(0xB8BAE6FD);
        c.drawText("SYSTEM · 120HZ", 48f, 82f, p);

        // Dual circular gauges row
        float gY = 200f, r = 64f;
        GlassCardArt.drawRing(c, 148f, gY, r, 13f, ramPct, 0x2E7DD3FC, 0xFF38BDF8);
        GlassCardArt.drawRing(c, 372f, gY, r, 13f, tempPct, 0x2E7DD3FC,
                tempC >= 40f ? 0xFFF59E0B : 0xFF00B4D8);

        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.create("sans-serif-bold", Typeface.BOLD));
        p.setTextSize(32f);
        p.setColor(0xFFF0F9FF);
        c.drawText(String.format(Locale.US, "%.1fG", usedGb), 148f, gY + 10f, p);
        c.drawText(String.format(Locale.US, "%.0f°C", tempC), 372f, gY + 10f, p);

        p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        p.setTextSize(22f);
        p.setColor(0xA6BAE6FD);
        c.drawText("RAM / " + String.format(Locale.US, "%.0fG", totalGb), 148f, gY + 98f, p);
        c.drawText(String.format(Locale.US, "%.2fV", voltMv / 1000f), 372f, gY + 98f, p);

        // Divider
        p.setColor(0x2890E0EF);
        c.drawRect(48f, 340f, W - 48f, 342f, p);

        // Wi-Fi bar
        p.setTextAlign(Paint.Align.LEFT);
        p.setTextSize(26f);
        p.setColor(0xFFE0F2FE);
        c.drawText("LINK  " + wifiTxt, 48f, 392f, p);
        GlassCardArt.drawPillBar(c, 48f, 412f, W - 96f, 14f, rssiPct,
                0x2E90E0EF, 0xFF0077B6, 0xFF7DD3FC);

        p.setTextSize(22f);
        p.setColor(0x99BAE6FD);
        c.drawText("UP · " + upStr, 48f, 466f, p);

        p.setTextAlign(Paint.Align.RIGHT);
        p.setColor(0xB87DD3FC);
        c.drawText("FEKA", W - 48f, 466f, p);

        RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_canvas);
        rv.setImageViewBitmap(R.id.card_image, bmp);

        Intent open = new Intent(Settings.ACTION_DEVICE_INFO_SETTINGS);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pi = PendingIntent.getActivity(
                ctx, 20, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        rv.setOnClickPendingIntent(R.id.card_image, pi);
        return rv;
    }
}
