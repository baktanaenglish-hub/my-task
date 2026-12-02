package com.mytasks.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;

/** Small home screen widget: one tap to dictate a task, one tap to type one. */
public class QuickAddWidgetProvider extends AppWidgetProvider {

    /** A button that opens the app and asks it to do `action` ("voice", "add" or "open"). */
    static PendingIntent launch(Context c, String action, int requestCode) {
        Intent i = new Intent(c, MainActivity.class);
        i.putExtra("action", action);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return PendingIntent.getActivity(c, requestCode, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) {
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_quick);
            v.setOnClickPendingIntent(R.id.q_title, launch(c, "open", 1));
            v.setOnClickPendingIntent(R.id.q_mic, launch(c, "voice", 2));
            v.setOnClickPendingIntent(R.id.q_add, launch(c, "add", 3));
            m.updateAppWidget(id, v);
        }
    }
}
