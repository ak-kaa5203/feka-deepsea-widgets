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

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** HyperOS 4 style 2x1 Clock + Battery Pill (Rustify Deep Sea Soft Light Glass) */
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
        Bitmap bmp = GlassCardArt.newCardBitmap(W, H, 124f);
        Canvas c = new Canvas(bmp);

        String time = new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
        int[] bat = SmartStackWidget.readBattery(ctx);
        boolean chg = bat[2] == 1;

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        p.setTextSize(102f);
        p.setLetterSpacing(-0.02f);
        p.setColor(0xFFF2FAFC);
        c.drawText(time, 52f, 160f, p);

        // Subtle divider
        p.setColor(0x32E2F1F5);
        c.drawRect(334f, 56f, 337f, H - 56f, p);

        // Mini battery ring right
        float rCx = 424f, rCy = H * 0.5f, rRad = 54f;
        GlassCardArt.drawRing(c, rCx, rCy, rRad, 12f, bat[0], 0x2CE2F1F5, chg ? 0xFF34D399 : 0xFF7DD3FC);

        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.create("sans-serif-bold", Typeface.BOLD));
        p.setTextSize(30f);
        p.setColor(Color.WHITE);
        c.drawText(bat[0] + "%", rCx, rCy + 11f, p);

        RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_canvas);
        rv.setImageViewBitmap(R.id.card_image, bmp);

        Intent open = new Intent(AlarmClock.ACTION_SHOW_ALARMS);
        open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        rv.setOnClickPendingIntent(R.id.card_image, PendingIntent.getActivity(
                ctx, 21, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        return rv;
    }
}
