package com.mytasks.app;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONObject;

/** Feeds the task rows to the checklist widget. */
public class TasksWidgetService extends RemoteViewsService {

    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) {
        return new Factory(getApplicationContext());
    }

    static class Factory implements RemoteViewsService.RemoteViewsFactory {
        private final Context ctx;
        private List<JSONObject> items = new ArrayList<>();

        Factory(Context ctx) {
            this.ctx = ctx;
        }

        @Override
        public void onCreate() {}

        @Override
        public void onDataSetChanged() {
            items = TasksStore.openTasks(ctx);
        }

        @Override
        public void onDestroy() {}

        @Override
        public int getCount() {
            return items.size();
        }

        @Override
        public RemoteViews getViewAt(int position) {
            JSONObject t = items.get(position);
            RemoteViews r = new RemoteViews(ctx.getPackageName(), R.layout.widget_item);
            r.setTextViewText(R.id.i_title, t.optString("title", ""));
            String when = TasksStore.label(t);
            r.setTextViewText(R.id.i_when, when);
            r.setViewVisibility(R.id.i_when, when.isEmpty() ? android.view.View.GONE : android.view.View.VISIBLE);
            r.setTextColor(R.id.i_when, TasksStore.isLate(t) ? Color.parseColor("#D93025") : ctx.getColor(R.color.w_muted));
            Intent fill = new Intent();
            fill.putExtra("taskId", t.optLong("id"));
            r.setOnClickFillInIntent(R.id.i_root, fill);
            return r;
        }

        @Override
        public RemoteViews getLoadingView() {
            return null;
        }

        @Override
        public int getViewTypeCount() {
            return 1;
        }

        @Override
        public long getItemId(int position) {
            return items.get(position).optLong("id", position);
        }

        @Override
        public boolean hasStableIds() {
            return true;
        }
    }
}
