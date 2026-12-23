package com.mlingui.wallpaper.widget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;

import com.mlingui.wallpaper.R;

public final class MlinguiClockWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        MlinguiWidgetUpdater.update(
                context, manager, ids, R.layout.mlingui_widget_clock_horizontal);
        MlinguiWidgetUpdater.scheduleMinuteUpdates(context);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null
                && MlinguiWidgetUpdater.ACTION_MINUTE_TICK.equals(intent.getAction())) {
            MlinguiWidgetUpdater.updateAll(context);
            return;
        }
        super.onReceive(context, intent);
    }

    @Override
    public void onDeleted(Context context, int[] appWidgetIds) {
        super.onDeleted(context, appWidgetIds);
        MlinguiWidgetUpdater.cancelMinuteUpdatesIfUnused(context);
    }

    @Override
    public void onDisabled(Context context) {
        super.onDisabled(context);
        MlinguiWidgetUpdater.cancelMinuteUpdatesIfUnused(context);
    }
}