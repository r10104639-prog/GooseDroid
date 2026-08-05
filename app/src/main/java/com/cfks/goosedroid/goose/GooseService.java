package com.cfks.goosedroid.goose;

import android.content.pm.ServiceInfo;
import android.view.WindowManager;
import android.app.*;
import android.content.Intent;
import android.os.*;
import android.graphics.PixelFormat;
import android.view.Gravity;
import com.cfks.goosedroid.*;
import android.app.PendingIntent;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.util.DisplayMetrics;
import androidx.core.app.NotificationCompat;
import java.math.BigDecimal;

public class GooseService extends Service {
    private static final int NOTIFICATION_ID = 1001;
    private static final String CHANNEL_ID = "goose_droid_channel";
    
    private WindowManager windowManager;
    private WindowManager.LayoutParams layoutParams;
    private GooseView gooseView;
    
    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        // Android 14+ 特殊处理
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            // 使用特殊类型或申请权限
            startForeground(NOTIFICATION_ID, createNotification(),
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(NOTIFICATION_ID, createNotification());
        }
        initFloatingWindow();
    }
    
    private void initFloatingWindow() {
        // 创建悬浮窗
        gooseView = new GooseView(this);
        GooseView.DrawSize = new BigDecimal(String.valueOf(GooseConfig.getDrawSize())).floatValue();;
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        layoutParams = new WindowManager.LayoutParams();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            layoutParams.type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else {
            layoutParams.type = WindowManager.LayoutParams.TYPE_PHONE;
        }
        layoutParams.format = PixelFormat.RGBA_8888;
        layoutParams.gravity = Gravity.RIGHT | Gravity.TOP;
        layoutParams.flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
        layoutParams.x = 0;
        layoutParams.y = 0;
        layoutParams.width = getScreenWidth();
        layoutParams.height = getScreenHeight();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Android 12 及更高版本防卡屏
            layoutParams.alpha = 0.5f;
        }
        
        windowManager.addView(gooseView, layoutParams);
    }
    
    private Notification createNotification() {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent, 
                PendingIntent.FLAG_IMMUTABLE);
        
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("GooseDroid")
                .setContentText("GooseDroid Running...")
                .setSmallIcon(R.drawable.ic_launcher)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build();
    }
    
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "GooseDroid Service",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("GooseDroid background service");
            NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            manager.createNotificationChannel(channel);
        }
    }
    
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }
    
    @Override
    public void onDestroy() {
        if (gooseView != null && windowManager != null) {
            windowManager.removeView(gooseView);
            gooseView = null;
        }
        super.onDestroy();
    }
    
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
    
    private int getScreenWidth() {
        WindowManager wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        DisplayMetrics metrics = new DisplayMetrics();
        wm.getDefaultDisplay().getMetrics(metrics);
        return metrics.widthPixels;
    }
    
    private int getScreenHeight() {
        WindowManager wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        DisplayMetrics metrics = new DisplayMetrics();
        wm.getDefaultDisplay().getMetrics(metrics);
        return metrics.heightPixels;
    }
}