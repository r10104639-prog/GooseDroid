package com.cfks.goosedroid.goose;

import android.content.Context;
import android.graphics.Canvas;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import com.cfks.goosedroid.goose.GooseDesktop.TheGoose;
import com.cfks.goosedroid.goose.SamEngine.Time;
import java.lang.ref.WeakReference;

public class GooseView extends SurfaceView implements SurfaceHolder.Callback {
    private static final String TAG = "GooseSurfaceView";
    private WeakReference<Context> ctxRef;
    private boolean canvasInit = false;
    private RenderThread renderThread;
    private boolean isRendering = false;
    private boolean isDestroyed = false;
    private int refreshRate = 16; // 约 60fps
    public static float DrawSize = 1.0f;
    
    public GooseView(Context context) {
        super(context);
        this.ctxRef = new WeakReference<>(context);
        getHolder().addCallback(this);
        setZOrderOnTop(true);
        getHolder().setFormat(android.graphics.PixelFormat.TRANSLUCENT);
    }
    
    public GooseView(Context context, int frameRefreshRate) {
        this(context);
        this.refreshRate = Math.max(1, frameRefreshRate);
    }
    
    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        Log.d(TAG, "surfaceCreated");
        isDestroyed = false;
        startRendering(holder);
    }
    
    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        Log.d(TAG, "surfaceChanged: " + width + "x" + height);
        // 处理尺寸变化
        if (renderThread != null) {
            renderThread.updateSize(width, height);
        }
    }
    
    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        Log.d(TAG, "surfaceDestroyed");
        isDestroyed = true;
        stopRendering();
    }
    
    private void startRendering(SurfaceHolder holder) {
        if (renderThread != null) {
            stopRendering();
        }
        
        isRendering = true;
        renderThread = new RenderThread(holder);
        renderThread.start();
        Log.d(TAG, "Rendering started");
    }
    
    public void stopRendering() {
        isRendering = false;
        if (renderThread != null) {
            renderThread.stopRendering();
            try {
                renderThread.join(1000);
            } catch (InterruptedException e) {
                Log.e(TAG, "Error waiting for render thread", e);
            }
            renderThread = null;
        }
        Log.d(TAG, "Rendering stopped");
    }
    
    public boolean isRendering() {
        return isRendering && renderThread != null && renderThread.isAlive();
    }
    
    // 设置刷新率
    public void setRefreshRate(int rate) {
        this.refreshRate = Math.max(1, rate);
        if (renderThread != null) {
            renderThread.setRefreshRate(refreshRate);
        }
    }
    
    @Override
    protected void onDetachedFromWindow() {
        Log.d(TAG, "onDetachedFromWindow");
        super.onDetachedFromWindow();
        stopRendering();
    }
    
    // 渲染线程
    private class RenderThread extends Thread {
        private SurfaceHolder holder;
        private boolean running = true;
        private int width = 0;
        private int height = 0;
        private int currentRefreshRate = refreshRate;
        private final Object lock = new Object();
        
        public RenderThread(SurfaceHolder holder) {
            this.holder = holder;
            setName("GooseRenderThread");
        }
        
        public void stopRendering() {
            running = false;
            synchronized (lock) {
                lock.notify();
            }
        }
        
        public void updateSize(int width, int height) {
            this.width = width;
            this.height = height;
        }
        
        public void setRefreshRate(int rate) {
            this.currentRefreshRate = Math.max(1, rate);
        }
        
        @Override
        public void run() {
            Log.d(TAG, "RenderThread started");
            
            while (running && !isDestroyed) {
                long startTime = System.currentTimeMillis();
                
                // 检查 Context 是否还存在
                if (ctxRef.get() == null) {
                    Log.w(TAG, "Context is null, stopping render thread");
                    break;
                }
                
                Canvas canvas = null;
                try {
                    // 锁定 Canvas
                    canvas = holder.lockCanvas();
                    if (canvas == null) {
                        // 如果无法锁定，等待一下再试
                        sleep(10);
                        continue;
                    }
                    
                    // 执行渲染
                    render(canvas);
                    
                } catch (SurfaceHolder.BadSurfaceTypeException e) {
                    Log.e(TAG, "Bad surface type", e);
                    break;
                } catch (IllegalArgumentException e) {
                    Log.e(TAG, "Illegal argument in rendering", e);
                    break;
                } catch (Exception e) {
                    Log.e(TAG, "Error in render thread", e);
                    break;
                } finally {
                    if (canvas != null) {
                        try {
                            holder.unlockCanvasAndPost(canvas);
                        } catch (Exception e) {
                            Log.e(TAG, "Error unlocking canvas", e);
                        }
                    }
                }
                
                // 控制帧率
                long elapsed = System.currentTimeMillis() - startTime;
                long sleepTime = currentRefreshRate - elapsed;
                if (sleepTime > 0) {
                    try {
                        synchronized (lock) {
                            lock.wait(sleepTime);
                        }
                    } catch (InterruptedException e) {
                        break;
                    }
                }
            }
            
            Log.d(TAG, "RenderThread stopped");
        }
        
        private void render(Canvas canvas) {
            try {
                // 清空画布
                canvas.drawColor(android.graphics.Color.TRANSPARENT, android.graphics.PorterDuff.Mode.CLEAR);
                
                // 应用缩放
                float width = getWidth() > 0 ? getWidth() : 1080;
                float height = getHeight() > 0 ? getHeight() : 1920;
                canvas.scale(DrawSize, DrawSize, width / 2, height / 2);
                
                // 初始化
                if (!canvasInit) {
                    Context context = ctxRef.get();
                    if (context != null) {
                        try {
                            TheGoose.Init(context, canvas);
                            canvasInit = true;
                            Log.d(TAG, "TheGoose initialized");
                        } catch (Exception e) {
                            Log.e(TAG, "Error initializing TheGoose", e);
                            return;
                        }
                    } else {
                        return;
                    }
                }
                
                // 更新和渲染
                try {
                    Time.TickTime();
                } catch (Exception e) {
                    Log.e(TAG, "Error in Time.TickTime", e);
                }
                
                try {
                    TheGoose.Tick();
                } catch (Exception e) {
                    Log.e(TAG, "Error in TheGoose.Tick", e);
                }
                
                try {
                    TheGoose.Render();
                } catch (Exception e) {
                    Log.e(TAG, "Error in TheGoose.Render", e);
                }
                
            } catch (Throwable t) {
                Log.e(TAG, "Fatal error in render", t);
                // 如果是致命错误，停止渲染
                running = false;
            }
        }
    }
}