package com.mlingui.wallpaper.widget;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;

import com.mlingui.wallpaper.R;

public final class MlinguiSquareClockWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        MlinguiWidgetUpdater.update(
                context, manager, ids, R.layout.mlingui_widget_clock_square);
        MlinguiWidgetUpdater.scheduleMinuteUpdates(context);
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