package com.cfks.goosedroid.service;

import android.app.Service;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LogService extends Service {

    public static final String ACTION_LOG_UPDATE = "com.cfks.goosedroid.LOG_UPDATE";
    public static final String EXTRA_LOG_ENTRY = "log_entry";
    public static final String EXTRA_LOG_COLOR = "log_color";
    public static final String ACTION_CLEAR_LOGS = "com.cfks.goosedroid.CLEAR_LOGS";
    public static final String ACTION_GET_LOGS = "com.cfks.goosedroid.GET_LOGS";
    public static final String ACTION_STOP_SERVICE = "com.cfks.goosedroid.STOP_LOG_SERVICE";

    private static final int MAX_LOG_COUNT = 1000;
    private static final List<LogEntry> logEntries = new ArrayList<>();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private ExecutorService logExecutor = Executors.newSingleThreadExecutor();
    private volatile boolean isCollecting = false;
    private Process logcatProcess;

    // 日志等级颜色
    public static final int COLOR_VERBOSE = 0xFF888888;
    public static final int COLOR_DEBUG = 0xFF2196F3;
    public static final int COLOR_INFO = 0xFF4CAF50;
    public static final int COLOR_WARN = 0xFFFF9800;
    public static final int COLOR_ERROR = 0xFFF44336;
    public static final int COLOR_FATAL = 0xFFD32F2F;

    public static class LogEntry {
        public String rawLog;
        public String displayText;
        public int color;

        public LogEntry(String rawLog, String displayText, int color) {
            this.rawLog = rawLog;
            this.displayText = displayText;
            this.color = color;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        startLogCollection();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getAction();
            if (ACTION_GET_LOGS.equals(action)) {
                sendAllLogs();
            } else if (ACTION_CLEAR_LOGS.equals(action)) {
                clearLogsInternal();
            } else if (ACTION_STOP_SERVICE.equals(action)) {
                stopSelf();
            }
        }
        return START_STICKY;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        stopLogCollection();
        logEntries.clear();
    }

    private void startLogCollection() {
        if (isCollecting) {
            return;
        }

        isCollecting = true;
        logExecutor.execute(() -> {
            try {
                // 清理之前的日志缓存
                Process clearProcess = Runtime.getRuntime().exec("logcat -c");
                clearProcess.waitFor();

                ProcessBuilder pb = new ProcessBuilder("logcat", "-v", "threadtime","*:E");
                logcatProcess = pb.start();
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(logcatProcess.getInputStream())
                );

                String line;
                while (isCollecting && (line = reader.readLine()) != null) {
                    if (!isCollecting) break;
                    final String logLine = line;
                    mainHandler.post(() -> addLogInternal(logLine));
                }

                reader.close();
            } catch (Exception e) {
                e.printStackTrace();
                // 降级方案：使用简单方式获取日志
                try {
                    Process simpleProcess = Runtime.getRuntime().exec("logcat -d");
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(simpleProcess.getInputStream())
                    );
                    String line;
                    while (isCollecting && (line = reader.readLine()) != null) {
                        if (!isCollecting) break;
                        final String logLine = line;
                        mainHandler.post(() -> addLogInternal(logLine));
                    }
                    reader.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
    }

    private void stopLogCollection() {
        isCollecting = false;
        if (logcatProcess != null) {
            try {
                logcatProcess.destroy();
            } catch (Exception e) {
                e.printStackTrace();
            }
            logcatProcess = null;
        }
        if (logExecutor != null) {
            logExecutor.shutdownNow();
        }
    }

    private void addLogInternal(String rawLog) {
        int color = parseLogColor(rawLog);
        String displayText = formatLogDisplay(rawLog);
        LogEntry entry = new LogEntry(rawLog, displayText, color);
        
        logEntries.add(entry);
        
        // 限制日志数量为300条
        while (logEntries.size() > MAX_LOG_COUNT) {
            logEntries.remove(0);
        }

        // 广播新的日志条目
        broadcastLogEntry(entry);
    }

    private void sendAllLogs() {
        // 发送所有已存储的日志
        for (LogEntry entry : logEntries) {
            broadcastLogEntry(entry);
        }
    }

    private void broadcastLogEntry(LogEntry entry) {
        Intent intent = new Intent(ACTION_LOG_UPDATE);
        intent.putExtra(EXTRA_LOG_ENTRY, entry.rawLog);
        intent.putExtra(EXTRA_LOG_COLOR, entry.color);
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
    }

    private void clearLogsInternal() {
        logEntries.clear();
        // 发送清除广播
        Intent intent = new Intent(ACTION_CLEAR_LOGS);
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
    }

    private int parseLogColor(String logLine) {
        String[] parts = logLine.split("\\s+");
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].matches("[VDIWEF]")) {
                String level = parts[i];
                switch (level) {
                    case "V": return COLOR_VERBOSE;
                    case "D": return COLOR_DEBUG;
                    case "I": return COLOR_INFO;
                    case "W": return COLOR_WARN;
                    case "E": return COLOR_ERROR;
                    case "F": return COLOR_FATAL;
                }
            }
        }
        return COLOR_INFO;
    }

    private String formatLogDisplay(String rawLog) {
        int colonIndex = rawLog.indexOf(": ");
        if (colonIndex > 0 && colonIndex < rawLog.length() - 2) {
            String timestamp = "";
            if (rawLog.length() > 15) {
                String[] parts = rawLog.split(" ");
                if (parts.length >= 3) {
                    timestamp = parts[0] + " " + parts[1] + " ";
                }
            }
            return timestamp + rawLog.substring(colonIndex + 2);
        }
        return rawLog;
    }

    public static List<LogEntry> getLogEntries() {
        return new ArrayList<>(logEntries);
    }

    public static void clearLogs(Context context) {
        Intent intent = new Intent(context, LogService.class);
        intent.setAction(ACTION_CLEAR_LOGS);
        context.startService(intent);
    }

    public static void requestLogs(Context context) {
        Intent intent = new Intent(context, LogService.class);
        intent.setAction(ACTION_GET_LOGS);
        context.startService(intent);
    }

    public static void stopService(Context context) {
        Intent intent = new Intent(context, LogService.class);
        intent.setAction(ACTION_STOP_SERVICE);
        context.startService(intent);
    }
}