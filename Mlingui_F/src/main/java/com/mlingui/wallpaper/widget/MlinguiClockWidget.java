package com.mlingui.wallpaper.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import com.mlingui.wallpaper.MainActivity;
import com.mlingui.wallpaper.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class MlinguiClockWidget extends AppWidgetProvider {
    private static final String ACTION_REFRESH = "com.mlingui.wallpaper.widget.REFRESH";

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        updateAll(context, manager, ids);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (intent != null && ACTION_REFRESH.equals(intent.getAction())) {
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            updateAll(context, manager,
                    manager.getAppWidgetIds(new ComponentName(context, MlinguiClockWidget.class)));
        }
    }

    private static void updateAll(Context context, AppWidgetManager manager, int[] ids) {
        String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
        String date = new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(new Date());

        for (int id : ids) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.mlingui_widget_clock);
            views.setTextViewText(R.id.mlingui_widget_time, time);
            views.setTextViewText(R.id.mlingui_widget_date, date);

            Intent launch = new Intent(context, MainActivity.class);
            PendingIntent pending = PendingIntent.getActivity(
                    context, 0, launch,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            views.setOnClickPendingIntent(R.id.mlingui_widget_root, pending);
            manager.updateAppWidget(id, views);
        }
    }
}