package com.cfks.goosedroid;

import android.app.Application;
import android.content.Context;
import com.cfks.goosedroid.utils.LanguageHelper;
import com.yc.toollib.tool.*;
import com.yc.toollib.crash.*;

public class AndroidApplication extends Application {
    private static AndroidApplication mInstance;
    
    @Override
    public void onCreate() {
        super.onCreate();
        // TODO: Implement this method
        mInstance = this;
 
        CrashHandler.getInstance().init(this, new CrashListener() {
            @Override
            public void againStartApp() {
                CrashToolUtils.startCrashListActivity(AndroidApplication.this);
            }
            @Override
            public void recordException(Throwable ex) {
            
            }
        });
        
        String langCode = LanguageHelper.getSavedLanguage(this);
        LanguageHelper.applyLocale(this, langCode);
    }
    
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LanguageHelper.updateContextLocale(base));
    }
    
    public static AndroidApplication getInstance() {
        return mInstance;
    }
}