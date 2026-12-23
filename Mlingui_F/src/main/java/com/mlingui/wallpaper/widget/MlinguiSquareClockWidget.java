package com.mlingui.wallpaper.widget;

import com.mlingui.wallpaper.R;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;

public final class MlinguiSquareClockWidget extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        MlinguiWidgetUpdater.update(context, manager, ids, R.layout.mlingui_widget_clock_square);
    }
}
