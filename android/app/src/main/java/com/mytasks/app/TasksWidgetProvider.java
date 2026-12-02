package com.mytasks.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;

/** Home screen widget: the open tasks as a checklist. Tap a task to mark it done. */
public class TasksWidgetProvider extends AppWidgetProvider {
    static final String ACTION_DONE = "com.mytasks.app.WIDGET_DONE";

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) m.updateAppWidget(id, build(c, id));
        m.notifyAppWidgetViewDataChanged(ids, R.id.w_list);
    }

    static RemoteViews build(Context c, int widgetId) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget_tasks);
        Intent svc = new Intent(c, TasksWidgetService.class);
        svc.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
        svc.setData(Uri.parse(svc.toUri(Intent.URI_INTENT_SCHEME)));
        v.setRemoteAdapter(R.id.w_list, svc);
        v.setEmptyView(R.id.w_list, R.id.w_empty);
        v.setOnClickPendingIntent(R.id.w_title, QuickAddWidgetProvider.launch(c, "open", 1));
        v.setOnClickPendingIntent(R.id.w_mic, QuickAddWidgetProvider.launch(c, "voice", 2));
        v.setOnClickPendingIntent(R.id.w_add, QuickAddWidgetProvider.launch(c, "add", 3));
        Intent tpl = new Intent(c, TasksWidgetProvider.class).setAction(ACTION_DONE);
        v.setPendingIntentTemplate(
            R.id.w_list,
            PendingIntent.getBroadcast(c, 0, tpl, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_MUTABLE)
        );
        return v;
    }

    @Override
    public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        if (ACTION_DONE.equals(i.getAction())) {
            long id = i.getLongExtra("taskId", 0);
            if (id != 0) TasksStore.setDone(c, id);
        }
    }
}
