package com.cfks.goosedroid.mod;

import java.util.function.Consumer;
import org.mozilla.javascript.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * GooseShared Java工具类 - 仅负责事件触发和API被调用
 */
public class GooseSharedTool {
    
    private final Context context;
    private final Scriptable scope;
    private final Scriptable gooseShared;
    
    // 缓存JS函数引用，提高调用效率
    private final Map<String, Function> eventCache = new ConcurrentHashMap<>();
    
    public GooseSharedTool(Context context, Scriptable scope) {
        this.context = context;
        this.scope = scope;
        this.gooseShared = (Scriptable) scope.get("GooseShared", scope);
    }
    
    // ==================== 事件触发（Java主动调用） ====================
    
    /**
     * 触发 PostModLoad 事件（无参数）
     */
    public void triggerPostModLoad() {
        callRaise("PostModLoad");
    }
    
    /**
     * 触发 PreTick 事件（传goose对象）
     */
    public void triggerPreTick(Scriptable goose) {
        callRaise("PreTick", goose);
    }
    
    /**
     * 触发 PostTick 事件（传goose对象）
     */
    public void triggerPostTick(Scriptable goose) {
        callRaise("PostTick", goose);
    }
    
    /**
     * 触发 PreUpdateRig 事件（传goose对象）
     */
    public void triggerPreUpdateRig(Scriptable goose) {
        callRaise("PreUpdateRig", goose);
    }
    
    /**
     * 触发 PostUpdateRig 事件（传goose对象）
     */
    public void triggerPostUpdateRig(Scriptable goose) {
        callRaise("PostUpdateRig", goose);
    }
    
    /**
     * 触发 PreRender 事件（传goose和g对象）
     */
    public void triggerPreRender(Scriptable goose, Scriptable g) {
        callRaise("PreRender", goose, g);
    }
    
    /**
     * 触发 PostRender 事件（传goose和g对象）
     */
    public void triggerPostRender(Scriptable goose, Scriptable g) {
        callRaise("PostRender", goose, g);
    }
    
    /**
     * 通用事件触发方法
     */
    private void callRaise(String eventName, Object... params) {
        String methodName = "raise" + eventName;
        Function func = eventCache.computeIfAbsent(methodName, k -> {
            Object obj = gooseShared.get(k, gooseShared);
            return (obj instanceof Function) ? (Function) obj : null;
        });
        
        if (func != null) {
            func.call(context, scope, gooseShared, params);
        }
    }
    
    // ==================== API提供（被JS调用） ====================
    
    /**
     * 获取API对象，注册到JS作用域供调用
     */
    public Scriptable createAPIWrapper() {
        Scriptable api = context.newObject(scope);
        
        // Goose API
        Scriptable gooseAPI = context.newObject(scope);
        gooseAPI.put("setSpeed", gooseAPI, new SetSpeedFunction());
        gooseAPI.put("setTargetOffscreen", gooseAPI, new SetTargetOffscreenFunction());
        gooseAPI.put("isGooseAtTarget", gooseAPI, new IsGooseAtTargetFunction());
        gooseAPI.put("getDistanceToTarget", gooseAPI, new GetDistanceToTargetFunction());
        gooseAPI.put("setCurrentTaskByID", gooseAPI, new SetCurrentTaskByIDFunction());
        gooseAPI.put("chooseRandomTask", gooseAPI, new ChooseRandomTaskFunction());
        gooseAPI.put("setTaskRoaming", gooseAPI, new SetTaskRoamingFunction());
        gooseAPI.put("playHonckSound", gooseAPI, new PlayHonckSoundFunction());
        
        // Helper API
        Scriptable helperAPI = context.newObject(scope);
        helperAPI.put("getModDirectory", helperAPI, new GetModDirectoryFunction());
        
        // TaskDatabase API
        Scriptable taskDBAPI = context.newObject(scope);
        taskDBAPI.put("getTaskIndexByID", taskDBAPI, new GetTaskIndexByIDFunction());
        taskDBAPI.put("getAllLoadedTaskIDs", taskDBAPI, new GetAllLoadedTaskIDsFunction());
        taskDBAPI.put("getRandomTaskID", taskDBAPI, new GetRandomTaskIDFunction());
        
        api.put("Goose", api, gooseAPI);
        api.put("Helper", api, helperAPI);
        api.put("TaskDatabase", api, taskDBAPI);
        
        return api;
    }
    
    /**
     * 将API注册到GooseShared.API中
     */
    public void registerAPI() {
        Scriptable api = createAPIWrapper();
        gooseShared.put("API", gooseShared, api);
    }
    
    // ==================== API函数实现（Java实现，被JS调用） ====================
    
    /**
     * Goose.setSpeed(speed)
     */
    private class SetSpeedFunction extends BaseFunction {
        @Override
        public Object call(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
            if (args.length > 0) {
                double speed = ((Number) args[0]).doubleValue();
                // 实际的设置速度逻辑
                System.out.println("[Java] Goose.setSpeed called: " + speed);
                // 这里调用您的游戏逻辑
                return Undefined.instance;
            }
            return Undefined.instance;
        }
    }
    
    /**
     * Goose.setTargetOffscreen(direction)
     */
    private class SetTargetOffscreenFunction extends BaseFunction {
        @Override
        public Object call(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
            if (args.length > 0) {
                int direction = ((Number) args[0]).intValue();
                System.out.println("[Java] Goose.setTargetOffscreen called: " + direction);
                return Undefined.instance;
            }
            return Undefined.instance;
        }
    }
    
    /**
     * Goose.isGooseAtTarget() -> boolean
     */
    private class IsGooseAtTargetFunction extends BaseFunction {
        @Override
        public Object call(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
            // 返回是否到达目标
            return false;
        }
    }
    
    /**
     * Goose.getDistanceToTarget() -> double
     */
    private class GetDistanceToTargetFunction extends BaseFunction {
        @Override
        public Object call(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
            // 返回到目标的距离
            return 100.0;
        }
    }
    
    /**
     * Goose.setCurrentTaskByID(taskID)
     */
    private class SetCurrentTaskByIDFunction extends BaseFunction {
        @Override
        public Object call(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
            if (args.length > 0) {
                String taskID = Context.toString(args[0]);
                System.out.println("[Java] Goose.setCurrentTaskByID: " + taskID);
                return Undefined.instance;
            }
            return Undefined.instance;
        }
    }
    
    /**
     * Goose.chooseRandomTask()
     */
    private class ChooseRandomTaskFunction extends BaseFunction {
        @Override
        public Object call(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
            System.out.println("[Java] Goose.chooseRandomTask called");
            return Undefined.instance;
        }
    }
    
    /**
     * Goose.setTaskRoaming()
     */
    private class SetTaskRoamingFunction extends BaseFunction {
        @Override
        public Object call(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
            System.out.println("[Java] Goose.setTaskRoaming called");
            return Undefined.instance;
        }
    }
    
    /**
     * Goose.playHonckSound()
     */
    private class PlayHonckSoundFunction extends BaseFunction {
        @Override
        public Object call(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
            System.out.println("[Java] Goose.playHonckSound called");
            return Undefined.instance;
        }
    }
    
    /**
     * Helper.getModDirectory() -> String
     */
    private class GetModDirectoryFunction extends BaseFunction {
        @Override
        public Object call(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
            // 返回模组目录
            return "./mods/";
        }
    }
    
    /**
     * TaskDatabase.getTaskIndexByID(taskID) -> int
     */
    private class GetTaskIndexByIDFunction extends BaseFunction {
        @Override
        public Object call(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
            if (args.length > 0) {
                String taskID = Context.toString(args[0]);
                // 根据taskID查找索引
                return 0;
            }
            return -1;
        }
    }
    
    /**
     * TaskDatabase.getAllLoadedTaskIDs() -> Array
     */
    private class GetAllLoadedTaskIDsFunction extends BaseFunction {
        @Override
        public Object call(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
            // 返回所有已加载任务ID数组
            NativeArray arr = new NativeArray(new Object[]{"task1", "task2", "task3"});
            return arr;
        }
    }
    
    /**
     * TaskDatabase.getRandomTaskID() -> String
     */
    private class GetRandomTaskIDFunction extends BaseFunction {
        @Override
        public Object call(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
            // 返回随机任务ID
            return "random_task";
        }
    }
    
    // ==================== GooseEntity 创建辅助 ====================
    
    /**
     * 创建GooseEntity对象（使用Java提供的tick/updateRig/render函数）
     */
    public Scriptable createGooseEntity(Function tick, Function updateRig, Function render) {
        Object constructor = gooseShared.get("GooseEntity", gooseShared);
        if (constructor instanceof Function) {
            return (Scriptable) ((Function) constructor).construct(context, scope, 
                new Object[]{tick, updateRig, render});
        }
        return null;
    }
    
    /**
     * 创建Tick函数（Java实现）
     */
    public Function createTickFunction(Consumer<Scriptable> tickLogic) {
        return new BaseFunction() {
            @Override
            public Object call(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
                if (args.length > 0 && args[0] instanceof Scriptable) {
                    tickLogic.accept((Scriptable) args[0]);
                }
                return Undefined.instance;
            }
        };
    }
}