package com.cfks.goosedroid.utils;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.Locale;

public class LanguageHelper {

    private static final String PREFS_NAME = "app_settings";
    private static final String KEY_LANGUAGE = "app_lang";

    public static void setLocale(Activity activity, String languageCode) {
        saveLanguage(activity, languageCode);
        applyLocale(activity.getApplicationContext(), languageCode);
        activity.recreate();
    }

    public static void applyLocale(Context context, String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);

        Resources resources = context.getResources();
        Configuration config = resources.getConfiguration();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocale(locale);
        } else {
            config.locale = locale;
        }

        resources.updateConfiguration(config, resources.getDisplayMetrics());
    }

    private static void saveLanguage(Context context, String languageCode) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_LANGUAGE, languageCode).apply();
    }

    public static String getSavedLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_LANGUAGE, "zh");
    }

    public static void showLanguageDialog(Activity activity) {
        String[] languages = {"中文", "English"};
        String[] languageCodes = {"zh", "en"};

        String currentLang = getSavedLanguage(activity);
        int checkedItem = currentLang.equals("en") ? 1 : 0;

        new MaterialAlertDialogBuilder(activity)
                .setTitle("选择语言 / Select Language")
                .setSingleChoiceItems(languages, checkedItem, (dialog, which) -> {
                    String selectedCode = languageCodes[which];
                    if (!selectedCode.equals(getSavedLanguage(activity))) {
                        setLocale(activity, selectedCode);
                    }
                    dialog.dismiss();
                })
                .setNegativeButton("取消 / Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }

    public static Context updateContextLocale(Context context) {
        String langCode = getSavedLanguage(context);
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);

        Configuration config = new Configuration(context.getResources().getConfiguration());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocale(locale);
        } else {
            config.locale = locale;
        }

        return context.createConfigurationContext(config);
    }
}