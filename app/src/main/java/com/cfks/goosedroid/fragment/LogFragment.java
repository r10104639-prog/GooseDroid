package com.cfks.goosedroid.fragment;

import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.cfks.goosedroid.R;
import com.cfks.goosedroid.service.LogService;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class LogFragment extends Fragment {

    private ListView listViewLogs;
    private LogAdapter adapter;
    private List<LogService.LogEntry> logEntries = new ArrayList<>();
    private BroadcastReceiver logReceiver;
    private FloatingActionButton fabClearLogs;

    // 自定义适配器
    private class LogAdapter extends ArrayAdapter<LogService.LogEntry> {
        LogAdapter(Context context, List<LogService.LogEntry> entries) {
            super(context, android.R.layout.simple_list_item_1, entries);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext())
                        .inflate(android.R.layout.simple_list_item_1, parent, false);
            }

            TextView textView = convertView.findViewById(android.R.id.text1);
            LogService.LogEntry entry = getItem(position);

            if (entry != null) {
                SpannableString spannableString = new SpannableString(entry.displayText);
                spannableString.setSpan(
                        new ForegroundColorSpan(entry.color),
                        0,
                        entry.displayText.length(),
                        Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                );
                textView.setText(spannableString);
            }

            return convertView;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_log, container, false);

        listViewLogs = view.findViewById(R.id.list_view_logs);
        fabClearLogs = view.findViewById(R.id.fab_clear_logs);

        adapter = new LogAdapter(requireContext(), logEntries);
        listViewLogs.setAdapter(adapter);

        // 设置长按复制
        listViewLogs.setOnItemLongClickListener((parent, view1, position, id) -> {
            LogService.LogEntry entry = adapter.getItem(position);
            if (entry != null) {
                copyToClipboard(entry.rawLog);
                Toast.makeText(getContext(), "Log Copied", Toast.LENGTH_SHORT).show();
                return true;
            }
            return false;
        });

        // 设置清除按钮点击事件
        fabClearLogs.setOnClickListener(v -> {
            clearAllLogs();
        });

        // 注册广播接收器
        registerLogReceiver();

        // 请求已有日志（服务已经在MainActivity中启动了）
        LogService.requestLogs(requireContext());

        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (logReceiver != null) {
            LocalBroadcastManager.getInstance(requireContext())
                    .unregisterReceiver(logReceiver);
            logReceiver = null;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // 请求最新日志
        if (isAdded()) {
            LogService.requestLogs(requireContext());
        }
        // 滚动到底部
        scrollToBottom();
    }

    private void registerLogReceiver() {
        logReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                if (LogService.ACTION_LOG_UPDATE.equals(action)) {
                    String rawLog = intent.getStringExtra(LogService.EXTRA_LOG_ENTRY);
                    int color = intent.getIntExtra(LogService.EXTRA_LOG_COLOR, LogService.COLOR_INFO);
                    
                    if (rawLog != null) {
                        String displayText = formatLogDisplay(rawLog);
                        LogService.LogEntry entry = new LogService.LogEntry(rawLog, displayText, color);
                        addLogEntry(entry);
                    }
                } else if (LogService.ACTION_CLEAR_LOGS.equals(action)) {
                    clearLogsInternal();
                }
            }
        };

        IntentFilter filter = new IntentFilter();
        filter.addAction(LogService.ACTION_LOG_UPDATE);
        filter.addAction(LogService.ACTION_CLEAR_LOGS);
        LocalBroadcastManager.getInstance(requireContext())
                .registerReceiver(logReceiver, filter);
    }

    private void addLogEntry(LogService.LogEntry entry) {
        if (logEntries == null || adapter == null) {
            return;
        }

        logEntries.add(entry);

        // 限制日志数量为300条
        while (logEntries.size() > 1000) {
            logEntries.remove(0);
        }

        adapter.notifyDataSetChanged();
        scrollToBottom();
    }

    private void clearAllLogs() {
        // 清除Service中的日志
        LogService.clearLogs(requireContext());
        // 清除本地列表（广播会触发清除，但为了防止延迟，先手动清除）
        clearLogsInternal();
    }

    private void clearLogsInternal() {
        if (logEntries != null) {
            logEntries.clear();
            adapter.notifyDataSetChanged();
        }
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

    private void scrollToBottom() {
        if (listViewLogs != null && adapter.getCount() > 0) {
            listViewLogs.setSelection(adapter.getCount() - 1);
        }
    }

    private void copyToClipboard(String text) {
        ClipboardManager clipboard = (ClipboardManager) requireContext()
                .getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Log", text);
        clipboard.setPrimaryClip(clip);
    }

    // 外部清除日志方法
    public static void clearLogs(Context context) {
        LogService.clearLogs(context);
    }
}