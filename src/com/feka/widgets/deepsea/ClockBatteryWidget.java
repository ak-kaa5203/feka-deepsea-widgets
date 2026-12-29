package com.feka.widgets.deepsea;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.BatteryManager;
import android.provider.AlarmClock;
import android.widget.RemoteViews;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ClockBatteryWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) {
            mgr.updateAppWidget(id, buildViews(ctx));
        }
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        super.onReceive(ctx, intent);
        String act = intent.getAction();
        if (Intent.ACTION_POWER_CONNECTED.equals(act)
                || Intent.ACTION_POWER_DISCONNECTED.equals(act)
                || Intent.ACTION_DATE_CHANGED.equals(act)
                || Intent.ACTION_TIME_CHANGED.equals(act)) {
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            int[] ids = mgr.getAppWidgetIds(new android.content.ComponentName(ctx, ClockBatteryWidget.class));
            onUpdate(ctx, mgr, ids);
        }
    }

    private RemoteViews buildViews(Context ctx) {
        int W = 520, H = 520;
        Bitmap bmp = GlassCardArt.newCardBitmap(W, H, 68f);
        Canvas c = new Canvas(bmp);

        // Read battery
        Intent bi = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int level = 0, scale = 100, tempTenths = 0, status = 0;
        if (bi != null) {
            level = bi.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
            scale = Math.max(1, bi.getIntExtra(BatteryManager.EXTRA_SCALE, 100));
            tempTenths = bi.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
            status = bi.getIntExtra(BatteryManager.EXTRA_STATUS, 0);
        }
        int pct = (int) (level * 100f / scale);
        boolean charging = status == BatteryManager.BATTERY_STATUS_CHARGING
                || status == BatteryManager.BATTERY_STATUS_FULL;
        String tempStr = String.format(Locale.US, "%.1f°C", tempTenths / 10f);

        Date now = new Date();
        String dateText = new SimpleDateFormat("EEE · dd MMM", Locale.US).format(now).toUpperCase(Locale.US);
        String hourText = new SimpleDateFormat("HH", Locale.US).format(now);
        String minText = new SimpleDateFormat("mm", Locale.US).format(now);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        // Top date pill label
        p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        p.setTextSize(28f);
        p.setLetterSpacing(0.10f);
        p.setColor(0xB8BAE6FD);
        c.drawText(dateText, 48f, 82f, p);

        // Subtle cyan dot on top right
        p.setColor(charging ? 0xFF34D399 : 0xFF38BDF8);
        c.drawCircle(W - 56f, 72f, 8f, p);

        // Bold vertical-ish editorial clock (Pinterest inspired!)
        p.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        p.setTextSize(148f);
        p.setLetterSpacing(-0.02f);
        p.setColor(0xFFF0F9FF);
        c.drawText(hourText + ":" + minText, 42f, 244f, p);

        // Battery label + bar (left half)
        p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        p.setTextSize(26f);
        p.setLetterSpacing(0.04f);
        p.setColor(0xCCE0F2FE);
        c.drawText((charging ? "CHG · " : "BAT · ") + pct + "%", 48f, 344f, p);

        GlassCardArt.drawPillBar(
                c, 48f, 366f, 242f, 16f, pct,
                0x3690E0EF,
                charging ? 0xFF10B981 : 0xFF00B4D8,
                charging ? 0xFF6EE7B7 : 0xFF7DD3FC);

        p.setTextSize(24f);
        p.setColor(0x99BAE6FD);
        c.drawText("POCO F4 · " + tempStr, 48f, 426f, p);

        // Circular glowing battery ring (bottom-right, mirrors Pinterest left screen!)
        float rCx = 408f, rCy = 382f, rRad = 66f;
        GlassCardArt.drawRing(
                c, rCx, rCy, rRad, 13f, pct,
                0x2E7DD3FC,
                charging ? 0xFF34D399 : 0xFF38BDF8);

        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.create("sans-serif-bold", Typeface.BOLD));
        p.setTextSize(34f);
        p.setColor(Color.WHITE);
        c.drawText(pct + "%", rCx, rCy + 12f, p);

        RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_canvas);
        rv.setImageViewBitmap(R.id.card_image, bmp);

        // Tap opens Clock app
        Intent open = new Intent(AlarmClock.ACTION_SHOW_ALARMS);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pi = PendingIntent.getActivity(
                ctx, 10, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        rv.setOnClickPendingIntent(R.id.card_image, pi);
        return rv;
    }
}
