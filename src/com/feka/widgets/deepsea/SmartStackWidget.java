package com.feka.widgets.deepsea;

import android.app.ActivityManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.BatteryManager;
import android.os.SystemClock;
import android.widget.RemoteViews;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * HyperOS 4 style 2x2 Smart Widget Stack (Rustify Deep Sea Soft Light Glass).
 * Tap anywhere on the card to cycle smoothly between 4 live panels with indicator dots:
 *   0 = Clock & Date   1 = Battery & Temp   2 = System (RAM & Uptime)   3 = Mini Calendar
 * Zero background polling or wakelocks (0% idle battery drain).
 */
public class SmartStackWidget extends AppWidgetProvider {

    static final String ACTION_NEXT = "com.feka.widgets.deepsea.ACTION_STACK_NEXT";
    private static final String PREFS = "smart_stack";
    private static final int PAGE_COUNT = 4;

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) {
            mgr.updateAppWidget(id, buildViews(ctx, id));
        }
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        super.onReceive(ctx, intent);
        String act = intent.getAction();
        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        if (ACTION_NEXT.equals(act)) {
            int id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
            if (id != AppWidgetManager.INVALID_APPWIDGET_ID) {
                SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                int cur = sp.getInt("page_" + id, 0);
                sp.edit().putInt("page_" + id, (cur + 1) % PAGE_COUNT).apply();
                mgr.updateAppWidget(id, buildViews(ctx, id));
            }
        } else if (Intent.ACTION_POWER_CONNECTED.equals(act)
                || Intent.ACTION_POWER_DISCONNECTED.equals(act)
                || Intent.ACTION_DATE_CHANGED.equals(act)
                || Intent.ACTION_TIME_CHANGED.equals(act)) {
            int[] ids = mgr.getAppWidgetIds(new ComponentName(ctx, SmartStackWidget.class));
            onUpdate(ctx, mgr, ids);
        }
    }

    private RemoteViews buildViews(Context ctx, int id) {
        int W = 520, H = 520;
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        int page = sp.getInt("page_" + id, 0) % PAGE_COUNT;

        // Distinct rich color palettes per carousel page (no monotonous all-same glass!)
        Bitmap bmp;
        switch (page) {
            case 1: // Forest Emerald (Battery)
                bmp = GlassCardArt.newThemedCard(W, H, 74f,
                        0xE80D2B22, 0xEE081B15, 0xF205120E,
                        0x3834D399, 0xA86EE7B7, 0x6610B981);
                break;
            case 2: // Obsidian Slate (System)
                bmp = GlassCardArt.newThemedCard(W, H, 74f,
                        0xE8171C28, 0xEE0F131B, 0xF20A0C12,
                        0x3438BDF8, 0xA8BAE6FD, 0x66818CF8);
                break;
            case 3: // Warm Dusk Plum/Espresso (Calendar)
                bmp = GlassCardArt.newThemedCard(W, H, 74f,
                        0xE8241926, 0xEE171019, 0xF20F0A11,
                        0x30F59E0B, 0xA8FDE68A, 0x66C084FC);
                break;
            default: // Deep Midnight Indigo (Clock, matches Noctalia!)
                bmp = GlassCardArt.newThemedCard(W, H, 74f,
                        0xE815152C, 0xEE0E0F20, 0xF2090915,
                        0x34818CF8, 0xB8C4B5FD, 0x70A5B4FC);
                break;
        }
        Canvas c = new Canvas(bmp);

        switch (page) {
            case 1: drawBatteryPage(ctx, c, W, H); break;
            case 2: drawSystemPage(ctx, c, W, H); break;
            case 3: drawCalendarPage(c, W, H); break;
            default: drawClockPage(ctx, c, W, H); break;
        }

        GlassCardArt.drawStackDots(c, W * 0.5f, H - 36f, page, PAGE_COUNT);

        RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_canvas);
        rv.setImageViewBitmap(R.id.card_image, bmp);

        Intent next = new Intent(ctx, SmartStackWidget.class);
        next.setAction(ACTION_NEXT);
        next.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
        PendingIntent pi = PendingIntent.getBroadcast(
                ctx, 100 + id, next, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        rv.setOnClickPendingIntent(R.id.card_image, pi);
        return rv;
    }

    private void drawClockPage(Context ctx, Canvas c, int W, int H) {
        Date now = new Date();
        String day = new SimpleDateFormat("EEEE", Locale.US).format(now).toUpperCase(Locale.US);
        String date = new SimpleDateFormat("dd MMM", Locale.US).format(now).toUpperCase(Locale.US);
        String hh = new SimpleDateFormat("HH", Locale.US).format(now);
        String mm = new SimpleDateFormat("mm", Locale.US).format(now);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Header chip
        p.setColor(0x28E2F1F5);
        c.drawRoundRect(new RectF(46f, 46f, 240f, 94f), 24f, 24f, p);
        p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        p.setTextSize(24f);
        p.setLetterSpacing(0.08f);
        p.setColor(0xDCEAF6FA);
        c.drawText("TAP · NEXT", 72f, 78f, p);

        p.setColor(0xFF7DD3FC);
        c.drawCircle(W - 58f, 70f, 8f, p);

        // Big stacked HyperOS clock
        p.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        p.setTextSize(156f);
        p.setLetterSpacing(-0.03f);
        p.setColor(0xFFF2FAFC);
        c.drawText(hh + ":" + mm, 42f, 290f, p);

        p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        p.setTextSize(30f);
        p.setLetterSpacing(0.08f);
        p.setColor(0xB8DCECF2);
        c.drawText(day + " · " + date, 48f, 382f, p);

        int[] bat = readBattery(ctx);
        p.setTextSize(25f);
        p.setColor(0x88DCECF2);
        c.drawText((bat[2] == 1 ? "CHARGING · " : "BATTERY · ") + bat[0] + "% · " + (bat[1] / 10f) + "°C", 48f, 428f, p);
    }

    private void drawBatteryPage(Context ctx, Canvas c, int W, int H) {
        int[] bat = readBattery(ctx);
        int pct = bat[0];
        String temp = String.format(Locale.US, "%.1f°C", bat[1] / 10f);
        boolean chg = bat[2] == 1;

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        p.setTextSize(26f);
        p.setLetterSpacing(0.10f);
        p.setColor(0xB8DCECF2);
        c.drawText(chg ? "CHARGING" : "BATTERY", 48f, 82f, p);

        float cx = W * 0.5f, cy = 248f, rad = 112f;
        GlassCardArt.drawRing(c, cx, cy, rad, 22f, pct, 0x26E2F1F5, chg ? 0xFF34D399 : 0xFF7DD3FC);

        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        p.setTextSize(76f);
        p.setColor(Color.WHITE);
        c.drawText(pct + "%", cx, cy + 20f, p);

        p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        p.setTextSize(26f);
        p.setColor(0xA6DCECF2);
        c.drawText(temp, cx, cy + 62f, p);

        GlassCardArt.drawPillBar(c, 58f, 412f, W - 116f, 18f, pct,
                0x2BE2F1F5, chg ? 0xFF10B981 : 0xFF00B4D8, 0xFFBAE6FD);
    }

    private void drawSystemPage(Context ctx, Canvas c, int W, int H) {
        ActivityManager am = (ActivityManager) ctx.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        if (am != null) am.getMemoryInfo(mi);
        float totalGb = mi.totalMem / (1024f * 1024f * 1024f);
        float usedGb = (mi.totalMem - mi.availMem) / (1024f * 1024f * 1024f);
        int ramPct = totalGb > 0 ? Math.round((usedGb / totalGb) * 100f) : 0;

        long upMin = SystemClock.elapsedRealtime() / 60000L;
        String upStr = (upMin / 60) + "h " + (upMin % 60) + "m";
        int[] bat = readBattery(ctx);

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        p.setTextSize(26f);
        p.setLetterSpacing(0.10f);
        p.setColor(0xB8DCECF2);
        c.drawText("SYSTEM · MUNCH", 48f, 82f, p);

        p.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
        p.setTextSize(84f);
        p.setColor(0xFFF2FAFC);
        c.drawText(ramPct + "%", 48f, 198f, p);

        p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        p.setTextSize(28f);
        p.setColor(0xB8DCECF2);
        c.drawText(String.format(Locale.US, "RAM %.1f / %.1f GB", usedGb, totalGb), 48f, 248f, p);

        GlassCardArt.drawPillBar(c, 48f, 272f, W - 96f, 18f, ramPct,
                0x2BE2F1F5, 0xFF00B4D8, 0xFFBAE6FD);

        // Two mini frosted stat chips
        p.setColor(0x20E2F1F5);
        c.drawRoundRect(new RectF(48f, 330f, 246f, 434f), 26f, 26f, p);
        c.drawRoundRect(new RectF(274f, 330f, W - 48f, 434f), 26f, 26f, p);

        p.setTextSize(22f);
        p.setColor(0x88DCECF2);
        c.drawText("UPTIME", 74f, 368f, p);
        c.drawText("TEMP", 300f, 368f, p);

        p.setTypeface(Typeface.create("sans-serif-bold", Typeface.BOLD));
        p.setTextSize(34f);
        p.setColor(Color.WHITE);
        c.drawText(upStr, 74f, 412f, p);
        c.drawText(String.format(Locale.US, "%.1f°C", bat[1] / 10f), 300f, 412f, p);
    }

    private void drawCalendarPage(Canvas c, int W, int H) {
        Calendar cal = Calendar.getInstance();
        int today = cal.get(Calendar.DAY_OF_MONTH);
        int maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        String month = new SimpleDateFormat("MMMM yyyy", Locale.US).format(cal.getTime()).toUpperCase(Locale.US);

        Calendar first = (Calendar) cal.clone();
        first.set(Calendar.DAY_OF_MONTH, 1);
        int startDow = first.get(Calendar.DAY_OF_WEEK) - 1; // 0=Sun

        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setTypeface(Typeface.create("sans-serif-bold", Typeface.BOLD));
        p.setTextSize(28f);
        p.setLetterSpacing(0.08f);
        p.setColor(0xE8F0F9FF);
        c.drawText(month, 48f, 82f, p);

        String[] dow = {"S", "M", "T", "W", "T", "F", "S"};
        float left = 54f, stepX = (W - 108f) / 6f;
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        p.setTextSize(22f);
        p.setColor(0x78DCECF2);
        for (int i = 0; i < 7; i++) {
            c.drawText(dow[i], left + i * stepX, 134f, p);
        }

        float rowY = 186f, stepY = 50f;
        for (int d = 1; d <= maxDay; d++) {
            int slot = startDow + d - 1;
            int col = slot % 7;
            int row = slot / 7;
            float x = left + col * stepX;
            float y = rowY + row * stepY;
            if (d == today) {
                p.setColor(0xD8E2F1F5);
                c.drawCircle(x, y - 9f, 21f, p);
                p.setTypeface(Typeface.create("sans-serif-black", Typeface.BOLD));
                p.setTextSize(24f);
                p.setColor(0xFF061A24);
                c.drawText(String.valueOf(d), x, y, p);
            } else {
                p.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
                p.setTextSize(24f);
                p.setColor(0xCCDCECF2);
                c.drawText(String.valueOf(d), x, y, p);
            }
        }
    }

    static int[] readBattery(Context ctx) {
        Intent bi = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int level = 0, scale = 100, temp = 0, status = 0;
        if (bi != null) {
            level = bi.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
            scale = Math.max(1, bi.getIntExtra(BatteryManager.EXTRA_SCALE, 100));
            temp = bi.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0);
            status = bi.getIntExtra(BatteryManager.EXTRA_STATUS, 0);
        }
        int pct = Math.round(level * 100f / scale);
        int chg = (status == BatteryManager.BATTERY_STATUS_CHARGING
                || status == BatteryManager.BATTERY_STATUS_FULL) ? 1 : 0;
        return new int[]{pct, temp, chg};
    }
}
