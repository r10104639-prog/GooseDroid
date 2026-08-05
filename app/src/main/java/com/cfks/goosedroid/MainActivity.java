package com.cfks.goosedroid;

import android.content.Context;
import android.content.Intent;
import android.content.res.AssetManager;
import com.cfks.goosedroid.goose.GooseConfig;
import com.cfks.goosedroid.mod.ModInfoReader;
import com.cfks.goosedroid.mod.ModManager;
import com.cfks.goosedroid.service.LogService;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import android.os.Bundle;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.cfks.goosedroid.utils.LanguageHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.cfks.goosedroid.fragment.HomeFragment;
import com.cfks.goosedroid.fragment.ModuleFragment;
import com.cfks.goosedroid.fragment.LogFragment;
import com.cfks.goosedroid.fragment.SettingsFragment;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import jiesheng.FileUtils;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private Fragment currentFragment;
    public static File rootPath = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        startLogService();
        
        rootPath = getExternalFilesDir(null);
        File configFile = new File(rootPath,"config.ini");
        if(!configFile.exists()){
            copyAssetsRecursively(this,"",rootPath,true);
        }

        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // 默认显示首页
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        bottomNavigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    loadFragment(new HomeFragment());
                    return true;
                } else if (itemId == R.id.nav_module) {
                    loadFragment(new ModuleFragment());
                    return true;
                } else if (itemId == R.id.nav_log) {
                    loadFragment(new LogFragment());
                    return true;
                } else if (itemId == R.id.nav_settings) {
                    loadFragment(new SettingsFragment());
                    return true;
                }
                return false;
            }
        });
        
        GooseConfig.loadFromIni(configFile);
        
        //加载本地模组
        try{
            List<File> jsFiles = scanJsFiles(new File(rootPath,"Mods"));
            for (File f : jsFiles) {
                String jsCode = FileUtils.readString(f);
                ModInfoReader mir = new ModInfoReader();
                mir.loadScript(ModuleFragment.readAssetsString(this,"GooseDroidModdingAPI.js")).loadScript(jsCode);
                Map<String, String> info = mir.get();
                String name = info.get("name");
                String author = info.get("author");
                String uuid = info.get("uuid");
                ModManager.Mod mod = new ModManager.Mod(name,author,uuid,f.getAbsolutePath());
                mod.enable = !f.getAbsolutePath().endsWith(".js.disable");
                ModManager.addMod(mod);
            }
        }catch(Exception e){
            throw new RuntimeException(e);
        }
    }

    private void loadFragment(Fragment fragment) {
        if (currentFragment != null && currentFragment.getClass() == fragment.getClass()) {
            return;
        }
        currentFragment = fragment;
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }
    
    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LanguageHelper.updateContextLocale(newBase));
    }
    
    public static boolean copyAssetsRecursively(Context context, String assetsPath, File targetFolder, boolean overwrite) {
        AssetManager am = context.getAssets();
        try {
            String[] list = am.list(assetsPath);
            if (list == null || list.length == 0) return true;
            if (!targetFolder.exists()) targetFolder.mkdirs();
            boolean allSuccess = true;
            for (String name : list) {
                String childAssetsPath = assetsPath.isEmpty() ? name : assetsPath + "/" + name;
                File targetFile = new File(targetFolder, name);
                try {
                    InputStream is = am.open(childAssetsPath);
                    if (is != null) {
                        if (targetFile.exists() && !overwrite) {
                            is.close();
                            continue;
                        }
                        OutputStream os = new FileOutputStream(targetFile);
                        byte[] buffer = new byte[4096];
                        int len;
                        while ((len = is.read(buffer)) != -1) os.write(buffer, 0, len);
                        os.close();
                        is.close();
                    }
                } catch (IOException e) {
                    if (!copyAssetsRecursively(context, childAssetsPath, targetFile, overwrite)) {
                        allSuccess = false;
                    }
                }
            }
            return allSuccess;
        } catch (IOException e) {
            return false;
        }
    }
    
    private void startLogService() {
        Intent intent = new Intent(this, LogService.class);
        startService(intent);
    }
    
    private void stopLogService() {
        Intent intent = new Intent(this, LogService.class);
        stopService(intent);
    }
    
    private List<File> scanJsFiles(File dir) {
        List<File> result = new ArrayList<>();
        if (dir == null || !dir.exists() || !dir.isDirectory()) {
            return result;
        }
        scan(dir, result);
        return result;
    }
    
    private void scan(File dir, List<File> list) {
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (file.isDirectory()) {
                scan(file, list);
            } else if (file.getName().toLowerCase().endsWith(".js") || file.getName().toLowerCase().endsWith(".js.disable")) {
                list.add(file);
            }
        }
    }
}