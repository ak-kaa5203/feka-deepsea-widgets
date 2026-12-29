package com.feka.widgets.deepsea;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.provider.AlarmClock;
import android.widget.RemoteViews;

/**
 * 2x1 Live Clock Pill with native TextClock (ticks EVERY SECOND natively, 0% battery/CPU polling!)
 * Styled with warm dark charcoal-slate matte surface (contrasts nicely with Liquid Glass folders!).
 */
public class ClockBatteryPillWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) mgr.updateAppWidget(id, buildViews(ctx));
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        super.onReceive(ctx, intent);
        String act = intent.getAction();
        if (Intent.ACTION_POWER_CONNECTED.equals(act)
                || Intent.ACTION_POWER_DISCONNECTED.equals(act)
                || Intent.ACTION_TIME_CHANGED.equals(act)) {
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            onUpdate(ctx, mgr, mgr.getAppWidgetIds(new ComponentName(ctx, ClockBatteryPillWidget.class)));
        }
    }

    private RemoteViews buildViews(Context ctx) {
        int W = 520, H = 248;
        Bitmap bmp = GlassCardArt.newThemedCard(
                W, H, 124f,
                0xEC1A1C24, 0xF0111319, 0xF40B0C11,
                0x2EF59E0B, 0x88FDE68A, 0x66A5B4FC);
        Canvas c = new Canvas(bmp);

        int[] bat = SmartStackWidget.readBattery(ctx);
        boolean chg = bat[2] == 1;

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Subtle divider before battery ring
        p.setColor(0x30E2E8F0);
        c.drawRect(364f, 62f, 367f, H - 62f, p);

        // Mini battery ring right
        float rCx = 438f, rCy = H * 0.5f, rRad = 48f;
        GlassCardArt.drawRing(c, rCx, rCy, rRad, 11f, bat[0], 0x2CE2E8F0, chg ? 0xFF34D399 : 0xFFF59E0B);

        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.create("sans-serif-bold", Typeface.BOLD));
        p.setTextSize(26f);
        p.setColor(Color.WHITE);
        c.drawText(bat[0] + "%", rCx, rCy + 10f, p);

        RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_live_clock_pill);
        rv.setImageViewBitmap(R.id.card_image, bmp);

        Intent open = new Intent(AlarmClock.ACTION_SHOW_ALARMS);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        rv.setOnClickPendingIntent(R.id.card_image, PendingIntent.getActivity(
                ctx, 21, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        return rv;
    }
}
