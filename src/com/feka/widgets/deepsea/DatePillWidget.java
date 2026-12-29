package com.feka.widgets.deepsea;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.widget.RemoteViews;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** HyperOS 4 style 2x1 Date & Device Temp Pill (Rustify Deep Sea Soft Light Glass, 0 GPS drain) */
public class DatePillWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) mgr.updateAppWidget(id, buildViews(ctx));
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        super.onReceive(ctx, intent);
        String act = intent.getAction();
        if (Intent.ACTION_DATE_CHANGED.equals(act) || Intent.ACTION_TIME_CHANGED.equals(act)) {
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            onUpdate(ctx, mgr, mgr.getAppWidgetIds(new ComponentName(ctx, DatePillWidget.class)));
        }
    }

    private RemoteViews buildViews(Context ctx) {
        int W = 520, H = 248;
        Bitmap bmp = GlassCardArt.newCardBitmap(W, H, 124f);
        Canvas c = new Canvas(bmp);

        Date now = new Date();
        String dd = new SimpleDateFormat("dd", Locale.US).format(now);
        String dayName = new SimpleDateFormat("EEEE", Locale.US).format(now).toUpperCase(Locale.US);
        String month = new SimpleDateFormat("MMM yyyy", Locale.US).format(now).toUpperCase(Locale.US);
        int[] bat = SmartStackWidget.readBattery(ctx);
        String temp = String.format(Locale.US, "%.1f°C", bat[1] / 10f);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        // Frosted circular date badge on left
        p.setColor(0xD8E2F1F5);
        c.drawCircle(118f, H * 0.5f, 70f, p);

        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        p.setTextSize(68f);
        p.setColor(0xFF061A24);
        c.drawText(dd, 118f, H * 0.5f + 24f, p);

        p.setTextAlign(Paint.Align.LEFT);
        p.setTypeface(Typeface.create("sans-serif-bold", Typeface.BOLD));
        p.setTextSize(34f);
        p.setLetterSpacing(0.06f);
        p.setColor(0xFFF2FAFC);
        c.drawText(dayName, 218f, 116f, p);

        p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        p.setTextSize(26f);
        p.setLetterSpacing(0.05f);
        p.setColor(0xB2DCECF2);
        c.drawText(month + " · " + temp, 218f, 160f, p);

        RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_canvas);
        rv.setImageViewBitmap(R.id.card_image, bmp);

        Intent cal = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALENDAR);
        cal.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        rv.setOnClickPendingIntent(R.id.card_image, PendingIntent.getActivity(
                ctx, 22, cal, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        return rv;
    }
}
