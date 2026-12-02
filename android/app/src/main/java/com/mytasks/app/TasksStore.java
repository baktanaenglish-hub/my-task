package com.mytasks.app;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** The task list as JSON, shared by the web UI (through TasksBridgePlugin) and the home screen widgets. */
final class TasksStore {
    private static final String PREFS = "mytasks";

    private TasksStore() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static String get(Context c) {
        return prefs(c).getString("tasks", "");
    }

    /** Called by the app: stores the list and refreshes the widgets. */
    static void save(Context c, String json) {
        prefs(c).edit().putString("tasks", json).apply();
        refreshWidgets(c);
    }

    /** True once if a widget changed the list while the app was away. */
    static boolean takeDirty(Context c) {
        boolean d = prefs(c).getBoolean("dirty", false);
        if (d) prefs(c).edit().putBoolean("dirty", false).apply();
        return d;
    }

    /** Called by the widget: marks one task done. */
    static void setDone(Context c, long id) {
        try {
            JSONArray arr = new JSONArray(get(c));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject t = arr.getJSONObject(i);
                if (t.optLong("id") == id) t.put("done", true);
            }
            prefs(c).edit().putString("tasks", arr.toString()).putBoolean("dirty", true).apply();
        } catch (JSONException ignored) {
        }
        refreshWidgets(c);
    }

    static void refreshWidgets(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, TasksWidgetProvider.class));
        if (ids.length > 0) m.notifyAppWidgetViewDataChanged(ids, R.id.w_list);
    }

    /** Open (not done) tasks: dated ones first by time, then undated. */
    static List<JSONObject> openTasks(Context c) {
        List<JSONObject> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(get(c));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject t = arr.getJSONObject(i);
                if (!t.optBoolean("done", false)) out.add(t);
            }
        } catch (JSONException ignored) {
        }
        Collections.sort(out, (a, b) -> Long.compare(dueOf(a), dueOf(b)));
        return out;
    }

    static long dueOf(JSONObject t) {
        return t.isNull("due") ? Long.MAX_VALUE : t.optLong("due", Long.MAX_VALUE);
    }

    static boolean isLate(JSONObject t) {
        if (t.isNull("due")) return false;
        long due = t.optLong("due");
        if (t.optBoolean("hasTime", false)) return due < System.currentTimeMillis();
        return due < startOfToday();
    }

    private static long startOfToday() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    /** "היום 17:00", "מחר", "3.12 · 2/5" */
    static String label(JSONObject t) {
        StringBuilder sb = new StringBuilder();
        if (!t.isNull("due")) {
            long due = t.optLong("due");
            long day = 86400000L;
            long today = startOfToday();
            Calendar d = Calendar.getInstance();
            d.setTimeInMillis(due);
            Calendar dd = (Calendar) d.clone();
            dd.set(Calendar.HOUR_OF_DAY, 0);
            dd.set(Calendar.MINUTE, 0);
            dd.set(Calendar.SECOND, 0);
            dd.set(Calendar.MILLISECOND, 0);
            long diff = Math.round((dd.getTimeInMillis() - today) / (double) day);
            if (diff == 0) sb.append("היום");
            else if (diff == 1) sb.append("מחר");
            else if (diff == -1) sb.append("אתמול");
            else sb.append(d.get(Calendar.DAY_OF_MONTH)).append('.').append(d.get(Calendar.MONTH) + 1);
            if (t.optBoolean("hasTime", false)) {
                sb.append(String.format(Locale.US, " %02d:%02d", d.get(Calendar.HOUR_OF_DAY), d.get(Calendar.MINUTE)));
            }
        }
        JSONArray subs = t.optJSONArray("subs");
        if (subs != null && subs.length() > 0) {
            int done = 0;
            for (int i = 0; i < subs.length(); i++) {
                JSONObject s = subs.optJSONObject(i);
                if (s != null && s.optBoolean("done", false)) done++;
            }
            if (sb.length() > 0) sb.append(" · ");
            sb.append(done).append('/').append(subs.length());
        }
        return sb.toString();
    }
}
