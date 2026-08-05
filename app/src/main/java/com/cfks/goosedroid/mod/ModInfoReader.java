package com.cfks.goosedroid.mod;

import org.mozilla.javascript.Context;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.NativeObject;
import org.mozilla.javascript.ScriptableObject;
import android.util.Log;
import java.util.Map;
import java.util.HashMap;

public class ModInfoReader {
    
    private static final String TAG = "ModInfoReader";
    private Context cx;
    private Scriptable scope;
    private Scriptable projectInfo;
    
    public ModInfoReader() {
        this.cx = Context.enter();
        this.cx.setOptimizationLevel(-1);
        this.scope = cx.initStandardObjects();
    }
    
    public ModInfoReader loadScript(String jsCode) {
        try {
            cx.evaluateString(scope, jsCode, "script", 1, null);
            Log.i(TAG, "JS脚本加载成功");
            Object obj = scope.get("ProjectInfo", scope);
            if (obj instanceof Scriptable) {
                this.projectInfo = (Scriptable) obj;
            }
        } catch (Exception e) {
            Log.e(TAG, "JS脚本加载失败", e);
        }
        return this;
    }
    
    public Map<String, String> get() {
        Map<String, String> result = new HashMap<>();
        if (projectInfo == null) {
            return result;
        }
        try {
            Object data = ScriptableObject.callMethod(projectInfo, "get", new Object[]{});
            if (data instanceof NativeObject) {
                NativeObject nativeData = (NativeObject) data;
                result.put("name", getString(nativeData, "name"));
                result.put("author", getString(nativeData, "author"));
                result.put("uuid", getString(nativeData, "uuid"));
            }
        } catch (Exception e) {
            Log.e(TAG, "获取信息失败", e);
        }
        return result;
    }
    
    public String getJSON() {
        if (projectInfo == null) {
            return "{}";
        }
        try {
            Object json = ScriptableObject.callMethod(projectInfo, "toJSON", new Object[]{});
            return json != null ? json.toString() : "{}";
        } catch (Exception e) {
            Log.e(TAG, "获取JSON失败", e);
            return "{}";
        }
    }
    
    public Map<String, String> getDefaults() {
        Map<String, String> result = new HashMap<>();
        if (projectInfo == null) {
            return result;
        }
        try {
            Object data = ScriptableObject.callMethod(projectInfo, "getDefaults", new Object[]{});
            if (data instanceof NativeObject) {
                NativeObject nativeData = (NativeObject) data;
                result.put("name", getString(nativeData, "name"));
                result.put("author", getString(nativeData, "author"));
                result.put("uuid", getString(nativeData, "uuid"));
            }
        } catch (Exception e) {
            Log.e(TAG, "获取默认值失败", e);
        }
        return result;
    }
    
    public boolean hasCustomValue() {
        if (projectInfo == null) {
            return false;
        }
        try {
            Object result = ScriptableObject.callMethod(projectInfo, "hasCustomValue", new Object[]{});
            return result != null && Boolean.parseBoolean(result.toString());
        } catch (Exception e) {
            Log.e(TAG, "检查自定义值失败", e);
            return false;
        }
    }
    
    private String getString(NativeObject obj, String key) {
        Object val = obj.get(key, obj);
        return val != null ? val.toString() : "";
    }
    
    public void close() {
        if (cx != null) {
            Context.exit();
        }
    }
}