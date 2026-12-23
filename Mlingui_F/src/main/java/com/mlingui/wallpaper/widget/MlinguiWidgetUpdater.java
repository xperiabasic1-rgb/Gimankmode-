package com.mlingui.wallpaper.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

import com.mlingui.wallpaper.MainActivity;
import com.mlingui.wallpaper.R;

final class MlinguiWidgetUpdater {
    private MlinguiWidgetUpdater() {}

    static void update(Context context, AppWidgetManager manager, int[] ids, int layoutId) {
        for (int id : ids) {
            RemoteViews views = new RemoteViews(context.getPackageName(), layoutId);
            Intent launch = new Intent(context, MainActivity.class);
            PendingIntent pending = PendingIntent.getActivity(
                    context, id, launch,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            views.setOnClickPendingIntent(R.id.mlingui_widget_root, pending);
            manager.updateAppWidget(id, views);
        }
    }
}