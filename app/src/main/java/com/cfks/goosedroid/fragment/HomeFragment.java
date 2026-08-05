package com.cfks.goosedroid.fragment;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.cfks.goosedroid.MainActivity;
import com.cfks.goosedroid.goose.GooseService;
import jiesheng.应用操作;
import com.cfks.goosedroid.utils.权限申请;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.cfks.goosedroid.R;

public class HomeFragment extends Fragment {
    private TextView tvStatus, tvDeviceInfo;
    private MaterialButton btnToggle;
    private 权限申请 权限申请1 = null;
    private SharedPreferences sharedPreferences;
    private boolean isRunning = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        tvStatus = view.findViewById(R.id.tv_status);
        tvDeviceInfo = view.findViewById(R.id.tv_device_info);
        btnToggle = view.findViewById(R.id.btn_toggle);
        
        权限申请1 = new 权限申请(getActivity());
        sharedPreferences = getActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);

        // 显示设备信息
        String deviceInfo = getString(R.string.device_info_template, 
                           Build.MANUFACTURER, 
                           Build.MODEL,
                           Build.VERSION.RELEASE,
                           Build.VERSION.SDK_INT);
        tvDeviceInfo.setText(deviceInfo);

        // 从SharedPreferences读取状态，并验证Service是否真的在运行
        isRunning = sharedPreferences.getBoolean("service_running", false) && isServiceRunning();

        btnToggle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleService();
            }
        });

        updateStatus();
        return view;
    }

    private void toggleService() {
        if (isRunning) {
            // 停止服务
            stopService();
        } else {
            // 启动服务
            startService();
        }
    }

    private void startService() {
        // 检查悬浮窗权限
        if (!权限申请1.是否有悬浮窗权限()) {
            应用操作.弹出提示(getActivity(), getString(R.string.permission_overlay_request));
            权限申请1.申请悬浮窗权限();
            return;
        }

        // 再次检查Service是否已经在运行
        if (isServiceRunning()) {
            isRunning = true;
            sharedPreferences.edit().putBoolean("service_running", true).apply();
            updateStatus();
            Toast.makeText(getContext(), getString(R.string.service_already_running), Toast.LENGTH_SHORT).show();
            return;
        }

        // 启动服务
        try {
            Intent serviceIntent = new Intent(getActivity(), GooseService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                getActivity().startForegroundService(serviceIntent);
            } else {
                getActivity().startService(serviceIntent);
            }
            
            isRunning = true;
            sharedPreferences.edit().putBoolean("service_running", true).apply();
            updateStatus();
            Toast.makeText(getContext(), getString(R.string.service_started), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), getString(R.string.service_start_failed, e.getMessage()), Toast.LENGTH_SHORT).show();
        }
    }

    private void stopService() {
        try {
            getActivity().stopService(new Intent(getActivity(), GooseService.class));
            isRunning = false;
            sharedPreferences.edit().putBoolean("service_running", false).apply();
            updateStatus();
            Toast.makeText(getContext(), getString(R.string.service_stopped), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), getString(R.string.service_stop_failed, e.getMessage()), Toast.LENGTH_SHORT).show();
        }
    }

    // 检查Service是否在运行
    private boolean isServiceRunning() {
        ActivityManager manager = (ActivityManager) getActivity().getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (GooseService.class.getName().equals(service.service.getClassName())) {
                return true;
            }
        }
        return false;
    }

    private void updateStatus() {
        if (isRunning) {
            tvStatus.setText(getString(R.string.status_running));
            tvStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark, null));
            btnToggle.setText(getString(R.string.stop));
            btnToggle.setIcon(ContextCompat.getDrawable(getContext(), R.drawable.pause_24));
            btnToggle.setBackgroundTintList(getResources().getColorStateList(android.R.color.holo_red_dark, null));
        } else {
            tvStatus.setText(getString(R.string.status_stopped));
            tvStatus.setTextColor(getResources().getColor(android.R.color.darker_gray, null));
            btnToggle.setText(getString(R.string.start));
            btnToggle.setIcon(ContextCompat.getDrawable(getContext(), R.drawable.play_arrow_24));
            btnToggle.setBackgroundTintList(getResources().getColorStateList(android.R.color.holo_green_dark, null));
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // 每次返回Fragment时同步真实状态
        boolean actualRunning = isServiceRunning();
        boolean savedRunning = sharedPreferences.getBoolean("service_running", false);
        
        // 如果实际状态与保存的状态不一致，以实际状态为准
        if (actualRunning != savedRunning) {
            isRunning = actualRunning;
            sharedPreferences.edit().putBoolean("service_running", actualRunning).apply();
            updateStatus();
        } else {
            isRunning = savedRunning;
            updateStatus();
        }
    }
}