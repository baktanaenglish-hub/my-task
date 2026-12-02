package com.mytasks.app;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/** Connects the web UI to the home screen widgets (see TasksStore). */
@CapacitorPlugin(name = "TasksBridge")
public class TasksBridgePlugin extends Plugin {

    @PluginMethod
    public void save(PluginCall call) {
        TasksStore.save(getContext(), call.getString("json", "[]"));
        call.resolve();
    }

    /** {json: stored list or "", dirty: a widget changed it since the last load} */
    @PluginMethod
    public void load(PluginCall call) {
        JSObject r = new JSObject();
        r.put("json", TasksStore.get(getContext()));
        r.put("dirty", TasksStore.takeDirty(getContext()));
        call.resolve(r);
    }

    /** {action: "voice" | "add" | "open" | null} - what a widget button asked for. */
    @PluginMethod
    public void launchAction(PluginCall call) {
        JSObject r = new JSObject();
        r.put("action", MainActivity.takeAction());
        call.resolve(r);
    }
}
