package com.cfks.goosedroid.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;
import java.io.FileInputStream;

public class FloatingAlertDialog {
    private static final String TAG = "FloatingAlertDialog";
    private static final long MIN_SHOW_INTERVAL = 300;

    private final Context context;
    private final WindowManager windowManager;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private WindowManager.LayoutParams layoutParams;
    private LinearLayout rootView;
    private boolean isShowing = false;
    private long lastShowTime = 0;

    private String dialogTitle = "";
    private String dialogMessage = "";
    private Object imageSource = null;
    private ImageView contentImageView;
    private TextView messageTextView;
    private TextView titleTextView;
    private LinearLayout contentLayout;
    private LinearLayout titleBar;

    private int width = 400;
    private int height = 400;
    private int posX = 100;
    private int posY = 100;

    private OnDismissListener onDismissListener;

    public interface OnDismissListener {
        void onDismiss();
    }

    public FloatingAlertDialog(Context context) {
        this.context = context;
        this.windowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
    }

    public FloatingAlertDialog setOnDismissListener(OnDismissListener listener) {
        this.onDismissListener = listener;
        return this;
    }

    public FloatingAlertDialog setTitle(String title) {
        this.dialogTitle = title != null ? title : "";
        mainHandler.post(() -> {
            if (titleTextView != null) {
                titleTextView.setText(this.dialogTitle);
                adjustTitleSize();
            }
        });
        return this;
    }

    public FloatingAlertDialog setMessage(String message) {
        this.dialogMessage = message;
        mainHandler.post(() -> {
            if (messageTextView != null) {
                messageTextView.setText(message);
                messageTextView.setVisibility(View.VISIBLE);
                adjustTextSize();
            }
        });
        return this;
    }

    public FloatingAlertDialog setImage(int resId) {
        this.imageSource = resId;
        mainHandler.post(() -> {
            if (contentImageView != null) {
                contentImageView.setImageResource(resId);
                contentImageView.setVisibility(View.VISIBLE);
                adjustImageLayout();
            }
        });
        return this;
    }

    public FloatingAlertDialog setImage(Bitmap bitmap) {
        this.imageSource = bitmap;
        mainHandler.post(() -> {
            if (contentImageView != null) {
                contentImageView.setImageBitmap(bitmap);
                contentImageView.setVisibility(View.VISIBLE);
                adjustImageLayout();
            }
        });
        return this;
    }

    public FloatingAlertDialog setImage(Drawable drawable) {
        this.imageSource = drawable;
        mainHandler.post(() -> {
            if (contentImageView != null) {
                contentImageView.setImageDrawable(drawable);
                contentImageView.setVisibility(View.VISIBLE);
                adjustImageLayout();
            }
        });
        return this;
    }

    public FloatingAlertDialog setImage(File imageFile) {
        if (imageFile != null && imageFile.exists()) {
            try (FileInputStream fis = new FileInputStream(imageFile)) {
                Bitmap bitmap = BitmapFactory.decodeStream(fis);
                if (bitmap != null) {
                    this.imageSource = bitmap;
                    mainHandler.post(() -> {
                        if (contentImageView != null) {
                            contentImageView.setImageBitmap(bitmap);
                            contentImageView.setVisibility(View.VISIBLE);
                            adjustImageLayout();
                        }
                    });
                }
            } catch (Exception e) {
                Log.e(TAG, "Failed to load image", e);
            }
        }
        return this;
    }

    public FloatingAlertDialog setImage(String filePath) {
        if (filePath != null) {
            return setImage(new File(filePath));
        }
        return this;
    }

    public FloatingAlertDialog setImageWithText(int resId, String text) {
        setImage(resId);
        setMessage(text);
        return this;
    }

    public FloatingAlertDialog setImageWithText(Bitmap bitmap, String text) {
        setImage(bitmap);
        setMessage(text);
        return this;
    }

    public FloatingAlertDialog setImageWithText(Drawable drawable, String text) {
        setImage(drawable);
        setMessage(text);
        return this;
    }

    public FloatingAlertDialog setImageWithText(File imageFile, String text) {
        setImage(imageFile);
        setMessage(text);
        return this;
    }

    public FloatingAlertDialog setImageWithText(String filePath, String text) {
        setImage(filePath);
        setMessage(text);
        return this;
    }

    public FloatingAlertDialog setImageVisible(boolean visible) {
        mainHandler.post(() -> {
            if (contentImageView != null) {
                contentImageView.setVisibility(visible ? View.VISIBLE : View.GONE);
                adjustImageLayout();
            }
        });
        return this;
    }

    public FloatingAlertDialog setMessageVisible(boolean visible) {
        mainHandler.post(() -> {
            if (messageTextView != null) {
                messageTextView.setVisibility(visible ? View.VISIBLE : View.GONE);
                adjustTextSize();
            }
        });
        return this;
    }

    public FloatingAlertDialog setPosition(int x, int y) {
        this.posX = x;
        this.posY = y;
        mainHandler.post(() -> {
            if (layoutParams != null && isShowing) {
                layoutParams.x = x;
                layoutParams.y = y;
                updateLayout();
            }
        });
        return this;
    }

    public FloatingAlertDialog setSize(int width, int height) {
        this.width = Math.max(width, 150);
        this.height = Math.max(height, 150);
        mainHandler.post(() -> {
            if (layoutParams != null && isShowing) {
                layoutParams.width = this.width;
                layoutParams.height = this.height;
                updateLayout();
                adjustAllContent();
            }
        });
        return this;
    }

    public FloatingAlertDialog setMinSize(int minWidth, int minHeight) {
        return this;
    }

    public FloatingAlertDialog setImageScaleType(ImageView.ScaleType scaleType) {
        mainHandler.post(() -> {
            if (contentImageView != null) {
                contentImageView.setScaleType(scaleType);
            }
        });
        return this;
    }

    private void createRootView() {
        rootView = new LinearLayout(context);
        rootView.setOrientation(LinearLayout.VERTICAL);
        rootView.setBackgroundColor(Color.WHITE);
        rootView.setClickable(true);
        rootView.setFocusable(true);

        // Windows风格边框
        rootView.setPadding(2, 2, 2, 2);

        FrameLayout.LayoutParams mainParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        rootView.setLayoutParams(mainParams);

        // 标题栏 (Windows经典蓝色)
        titleBar = new LinearLayout(context);
        titleBar.setOrientation(LinearLayout.HORIZONTAL);
        titleBar.setBackgroundColor(Color.parseColor("#2196F3"));
        titleBar.setPadding(20, 15, 15, 15);
        titleBar.setClickable(true);
        titleBar.setFocusable(true);

        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        titleBar.setLayoutParams(titleParams);

        titleTextView = new TextView(context);
        titleTextView.setText(dialogTitle);
        titleTextView.setTextColor(Color.WHITE);
        titleTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1
        );
        titleTextView.setLayoutParams(textParams);
        titleBar.addView(titleTextView);

        // 关闭按钮
        TextView closeText = new TextView(context);
        closeText.setText("✕");
        closeText.setTextColor(Color.WHITE);
        closeText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        closeText.setPadding(10, 0, 0, 0);
        closeText.setClickable(true);
        closeText.setOnClickListener(v -> dismiss());
        LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        closeText.setLayoutParams(closeParams);
        titleBar.addView(closeText);

        rootView.addView(titleBar);

        // 内容区域
        contentLayout = new LinearLayout(context);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(20, 20, 20, 20);
        contentLayout.setBackgroundColor(Color.WHITE);

        LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1
        );
        contentLayout.setLayoutParams(contentParams);

        contentImageView = new ImageView(context);
        contentImageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        contentImageView.setVisibility(View.GONE);
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1
        );
        imageParams.setMargins(0, 0, 0, 10);
        contentImageView.setLayoutParams(imageParams);
        contentLayout.addView(contentImageView);

        messageTextView = new TextView(context);
        messageTextView.setVisibility(View.GONE);
        messageTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        messageTextView.setTextColor(Color.BLACK);
        LinearLayout.LayoutParams msgParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        messageTextView.setLayoutParams(msgParams);
        contentLayout.addView(messageTextView);

        rootView.addView(contentLayout);
    }

    // 调整标题文字大小
    private void adjustTitleSize() {
        if (titleTextView == null) return;
        String title = titleTextView.getText().toString();
        if (title.isEmpty()) return;
        
        int maxWidth = width - 80;
        float textSize = 18;
        titleTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSize);
        
        titleTextView.measure(View.MeasureSpec.makeMeasureSpec(maxWidth, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        while (titleTextView.getMeasuredWidth() > maxWidth && textSize > 10) {
            textSize -= 1;
            titleTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSize);
            titleTextView.measure(View.MeasureSpec.makeMeasureSpec(maxWidth, View.MeasureSpec.AT_MOST),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        }
    }

    // 调整文字大小
    private void adjustTextSize() {
        if (messageTextView == null || messageTextView.getVisibility() != View.VISIBLE) return;
        String text = messageTextView.getText().toString();
        if (text.isEmpty()) return;
        
        int maxWidth = width - 60;
        int maxHeight = height - 150;
        
        float textSize = 16;
        messageTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSize);
        
        messageTextView.measure(View.MeasureSpec.makeMeasureSpec(maxWidth, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(maxHeight, View.MeasureSpec.AT_MOST));
        
        while ((messageTextView.getMeasuredWidth() > maxWidth || 
                messageTextView.getMeasuredHeight() > maxHeight) && textSize > 8) {
            textSize -= 1;
            messageTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSize);
            messageTextView.measure(View.MeasureSpec.makeMeasureSpec(maxWidth, View.MeasureSpec.AT_MOST),
                    View.MeasureSpec.makeMeasureSpec(maxHeight, View.MeasureSpec.AT_MOST));
        }
    }

    // 调整图片布局
    private void adjustImageLayout() {
        if (contentImageView == null || contentImageView.getVisibility() != View.VISIBLE) return;
        
        int imageHeight = height - 150;
        int imageWidth = width - 60;
        
        if (messageTextView != null && messageTextView.getVisibility() == View.VISIBLE) {
            imageHeight = (height - 150) / 2;
        }
        
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) contentImageView.getLayoutParams();
        params.height = Math.max(imageHeight, 100);
        params.width = ViewGroup.LayoutParams.MATCH_PARENT;
        contentImageView.setLayoutParams(params);
        
        if (imageHeight < 100) {
            contentImageView.setScaleType(ImageView.ScaleType.CENTER);
        } else {
            contentImageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        }
    }

    // 调整所有内容
    private void adjustAllContent() {
        adjustTitleSize();
        adjustTextSize();
        adjustImageLayout();
    }

    public void show() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastShowTime < MIN_SHOW_INTERVAL) {
            Log.e(TAG, "Show called too frequently, ignored");
            return;
        }
        lastShowTime = currentTime;

        mainHandler.post(() -> {
            if (isShowing && rootView != null) {
                try {
                    windowManager.removeView(rootView);
                    Log.e(TAG, "Removed old view before showing new one");
                } catch (Exception e) {
                    Log.e(TAG, "Failed to remove old view", e);
                }
                isShowing = false;
                rootView = null;
                layoutParams = null;
            }

            try {
                createRootView();

                if (imageSource != null) {
                    if (imageSource instanceof Integer) {
                        contentImageView.setImageResource((Integer) imageSource);
                    } else if (imageSource instanceof Bitmap) {
                        contentImageView.setImageBitmap((Bitmap) imageSource);
                    } else if (imageSource instanceof Drawable) {
                        contentImageView.setImageDrawable((Drawable) imageSource);
                    }
                    contentImageView.setVisibility(View.VISIBLE);
                }

                if (dialogMessage != null && !dialogMessage.isEmpty()) {
                    messageTextView.setText(dialogMessage);
                    messageTextView.setVisibility(View.VISIBLE);
                }

                layoutParams = new WindowManager.LayoutParams();
                layoutParams.gravity = Gravity.TOP | Gravity.START;
                layoutParams.x = posX;
                layoutParams.y = posY;
                layoutParams.width = width;
                layoutParams.height = height;
                layoutParams.format = PixelFormat.OPAQUE;

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    layoutParams.type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
                } else {
                    layoutParams.type = WindowManager.LayoutParams.TYPE_SYSTEM_ALERT;
                }

                // 修改：允许坐标在屏幕外
                layoutParams.flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS; // 添加此标志允许超出屏幕边界

                windowManager.addView(rootView, layoutParams);

                adjustAllContent();

                setupDrag();
                isShowing = true;

                Log.e(TAG, "Dialog shown successfully at: " + posX + ", " + posY);
                Log.e(TAG, "Dialog size: " + width + "x" + height);

            } catch (Exception e) {
                Log.e(TAG, "Failed to show dialog", e);
                isShowing = false;
                rootView = null;
                layoutParams = null;
            }
        });
    }

    private void updateLayout() {
        if (rootView != null && layoutParams != null && windowManager != null) {
            try {
                windowManager.updateViewLayout(rootView, layoutParams);
                adjustAllContent();
            } catch (Exception e) {
                Log.e(TAG, "Failed to update layout", e);
            }
        }
    }

    public void dismiss() {
        mainHandler.post(() -> {
            if (isShowing && rootView != null) {
                try {
                    if (onDismissListener != null) {
                        onDismissListener.onDismiss();
                    }
                    windowManager.removeView(rootView);
                    Log.e(TAG, "Dialog dismissed");
                } catch (Exception e) {
                    Log.e(TAG, "Failed to dismiss", e);
                } finally {
                    isShowing = false;
                    rootView = null;
                    contentImageView = null;
                    messageTextView = null;
                    titleTextView = null;
                    contentLayout = null;
                    titleBar = null;
                    layoutParams = null;
                }
            }
        });
    }

    public boolean isShowing() {
        return isShowing;
    }

    // 标题栏拖动（按住即拖动）
    private void setupDrag() {
        if (rootView == null || titleBar == null) return;

        final float[] startX = new float[1];
        final float[] startY = new float[1];
        final int[] windowX = new int[1];
        final int[] windowY = new int[1];

        titleBar.setOnTouchListener((v, event) -> {
            if (layoutParams == null) return false;

            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    startX[0] = event.getRawX();
                    startY[0] = event.getRawY();
                    windowX[0] = layoutParams.x;
                    windowY[0] = layoutParams.y;
                    return true;

                case MotionEvent.ACTION_MOVE:
                    int dx = (int) (event.getRawX() - startX[0]);
                    int dy = (int) (event.getRawY() - startY[0]);
                    layoutParams.x = windowX[0] + dx;
                    layoutParams.y = windowY[0] + dy;
                    updateLayout();
                    return true;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    return true;
            }
            return false;
        });
    }
}