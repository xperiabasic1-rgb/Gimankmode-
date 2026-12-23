package com.mlingui.wallpaper.widget;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import com.mlingui.wallpaper.MainActivity;
import com.mlingui.wallpaper.R;

import java.util.Calendar;
import java.util.Locale;

final class MlinguiWidgetUpdater {
    static final String ACTION_MINUTE_TICK =
            "com.mlingui.wallpaper.widget.ACTION_MINUTE_TICK";
    private static final long MINUTE_MS = 60_000L;
    private static final int ALARM_REQUEST_CODE = 4812;

    private MlinguiWidgetUpdater() {}

    static void update(Context context, AppWidgetManager manager, int[] ids, int layoutId) {
        Calendar now = Calendar.getInstance();
        String time = String.format(
                Locale.US, "%02d%02d",
                now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE));

        int[] viewIds = {
                R.id.mlingui_digit_1,
                R.id.mlingui_digit_2,
                R.id.mlingui_digit_3,
                R.id.mlingui_digit_4
        };

        for (int id : ids) {
            RemoteViews views = new RemoteViews(context.getPackageName(), layoutId);
            for (int i = 0; i < 4; i++) {
                views.setImageViewResource(viewIds[i], digitResource(time.charAt(i)));
            }

            Intent launch = new Intent(context, MainActivity.class);
            PendingIntent pending = PendingIntent.getActivity(
                    context, id, launch,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            views.setOnClickPendingIntent(R.id.mlingui_widget_root, pending);
            manager.updateAppWidget(id, views);
        }
    }

    static void updateAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] horizontal = manager.getAppWidgetIds(
                new ComponentName(context, MlinguiClockWidget.class));
        int[] square = manager.getAppWidgetIds(
                new ComponentName(context, MlinguiSquareClockWidget.class));

        update(context, manager, horizontal, R.layout.mlingui_widget_clock_horizontal);
        update(context, manager, square, R.layout.mlingui_widget_clock_square);

        if (horizontal.length == 0 && square.length == 0) {
            cancelMinuteUpdates(context);
        }
    }

    static void scheduleMinuteUpdates(Context context) {
        AlarmManager alarm = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarm == null) return;

        Intent tick = new Intent(context, MlinguiClockWidget.class);
        tick.setAction(ACTION_MINUTE_TICK);
        PendingIntent pending = PendingIntent.getBroadcast(
                context, ALARM_REQUEST_CODE, tick,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        long now = System.currentTimeMillis();
        long firstTick = (now / MINUTE_MS + 1L) * MINUTE_MS;
        alarm.setInexactRepeating(
                AlarmManager.RTC, firstTick, MINUTE_MS, pending);
    }

    static void cancelMinuteUpdatesIfUnused(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int horizontal = manager.getAppWidgetIds(
                new ComponentName(context, MlinguiClockWidget.class)).length;
        int square = manager.getAppWidgetIds(
                new ComponentName(context, MlinguiSquareClockWidget.class)).length;
        if (horizontal == 0 && square == 0) cancelMinuteUpdates(context);
    }

    private static void cancelMinuteUpdates(Context context) {
        AlarmManager alarm = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent tick = new Intent(context, MlinguiClockWidget.class);
        tick.setAction(ACTION_MINUTE_TICK);
        PendingIntent pending = PendingIntent.getBroadcast(
                context, ALARM_REQUEST_CODE, tick,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        if (alarm != null) alarm.cancel(pending);
        pending.cancel();
    }

    private static int digitResource(char digit) {
        switch (digit) {
            case '0': return R.drawable.mlingui_digit_0;
            case '1': return R.drawable.mlingui_digit_1;
            case '2': return R.drawable.mlingui_digit_2;
            case '3': return R.drawable.mlingui_digit_3;
            case '4': return R.drawable.mlingui_digit_4;
            case '5': return R.drawable.mlingui_digit_5;
            case '6': return R.drawable.mlingui_digit_6;
            case '7': return R.drawable.mlingui_digit_7;
            case '8': return R.drawable.mlingui_digit_8;
            case '9': return R.drawable.mlingui_digit_9;
            default: return R.drawable.mlingui_digit_0;
        }
    }
}