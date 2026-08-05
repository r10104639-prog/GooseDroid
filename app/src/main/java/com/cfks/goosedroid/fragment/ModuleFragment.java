package com.cfks.goosedroid.fragment;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.cfks.goosedroid.MainActivity;
import com.cfks.goosedroid.R;
import com.cfks.goosedroid.goose.GooseConfig;
import com.cfks.goosedroid.mod.ModInfoReader;
import com.cfks.goosedroid.mod.ModManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Map;
import javax.script.ScriptEngine;
import jiesheng.FileUtils;
import jiesheng.应用操作;
import jiesheng.文件操作;

public class ModuleFragment extends Fragment {

    private SwitchMaterial switchModule;
    private LinearLayout moduleListContainer;
    private MaterialButton btnImport, btnShop;
    private ActivityResultLauncher<String[]> jsPickerLauncher;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_module, container, false);

        switchModule = view.findViewById(R.id.switch_module);
        switchModule.setChecked(GooseConfig.isEnableMods());
        moduleListContainer = view.findViewById(R.id.module_list_container);
        btnImport = view.findViewById(R.id.btn_import);
        btnShop = view.findViewById(R.id.btn_shop);
        
        jsPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            uri -> { 
                if (uri != null) {
                    importMod(uri);
                }else{
                    应用操作.弹出提示(getContext(),getString(R.string.mod_import_failed));
                }
            }
        );
        
        switchModule.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                GooseConfig.setEnableMods(isChecked);
                GooseConfig.saveToIni(new File(MainActivity.rootPath, "config.ini"));
                Toast.makeText(getContext(), 
                    isChecked ? getString(R.string.module_enabled) : getString(R.string.module_disabled), 
                    Toast.LENGTH_SHORT).show();
            }
        });

        btnImport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                jsPickerLauncher.launch(new String[]{"*/*"});
            }
        });

        btnShop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(getContext(), getString(R.string.open_module_shop), Toast.LENGTH_SHORT).show();
            }
        });
        
        autoAddMods();

        return view;
    }
    
    private void importMod(Uri uri) {
        try (InputStream is = getActivity().getContentResolver().openInputStream(uri);
            BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            String jsCode = content.toString();
            ModInfoReader mir = new ModInfoReader();
            mir.loadScript(readAssetsString(getContext(),"GooseDroidModdingAPI.js")).loadScript(jsCode);
            Map<String, String> info = mir.get();
            String name = info.get("name");
            String author = info.get("author");
            String uuid = info.get("uuid");
            File jsFile = new File(MainActivity.rootPath,"Mods");
            jsFile = new File(jsFile,name);
            jsFile = new File(jsFile,getFileNameFromUri(getContext(),uri));
            FileUtils.write(jsFile,jsCode);
            ModManager.Mod mod = new ModManager.Mod(name,author,uuid,jsFile.getAbsolutePath());
            mod.enable = true;
            if(ModManager.containsMod(mod.uuid)){
                mod.enable = ModManager.getMod(mod.uuid).enable;
                ModManager.updateMod(mod);
            }else{
                ModManager.addMod(mod);
            }
            autoAddMods();
            应用操作.弹出提示(getContext(),getString(R.string.mod_import_success));
        } catch (Exception e) {
            应用操作.弹出提示(getContext(),getString(R.string.mod_import_failed));
            throw new RuntimeException(e);
        }
    }
    
    public String getFileNameFromUri(Context context, Uri uri) {
        String fileName = null;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (nameIndex != -1) {
                        fileName = cursor.getString(nameIndex);
                    }
                }
            }
        }
        if (fileName == null) {
            fileName = uri.getPath();
            if (fileName != null) {
                int lastSlash = fileName.lastIndexOf('/');
                if (lastSlash != -1) {
                    fileName = fileName.substring(lastSlash + 1);
                }
            }
        }
        return fileName;
    }
    
    public static String readAssetsString(Context context, String fileName) {
        try (InputStream is = context.getAssets().open(fileName);
            BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            return sb.toString();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void autoAddMods() {
        moduleListContainer.removeAllViews();
        for (ModManager.Mod mod : ModManager.getAllMods()) {
            View moduleItem = LayoutInflater.from(getContext()).inflate(R.layout.item_module, moduleListContainer, false);
            android.widget.TextView tvName = moduleItem.findViewById(R.id.tv_module_name);
            android.widget.TextView tvAuthor = moduleItem.findViewById(R.id.tv_author_name);
            SwitchMaterial switchModuleItem = moduleItem.findViewById(R.id.switch_module_item);
            ImageView deleteBtn = moduleItem.findViewById(R.id.iv_delete);
            tvName.setText(mod.name);
            tvAuthor.setText(mod.author);
            switchModuleItem.setChecked(mod.enable);
            switchModuleItem.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    String jsFileName = 文件操作.取文件名(mod.jsPath);
                    File newJsPath = new File(mod.jsPath.replace(jsFileName,""),isChecked ? jsFileName.replace(".js.disable",".js") : (jsFileName.endsWith(".js.disable") ? jsFileName : jsFileName + ".disable"));
                    new File(mod.jsPath).renameTo(newJsPath);
                    mod.jsPath = newJsPath.getAbsolutePath();
                    mod.enable = isChecked;
                    ModManager.updateMod(mod);
                    Toast.makeText(getContext(), 
                        mod.name + (isChecked ? getString(R.string.module_loaded) : getString(R.string.module_unloaded)), 
                        Toast.LENGTH_SHORT).show();
                }
            });
            deleteBtn.setOnClickListener(v -> {
                ModManager.removeMod(mod.uuid);
                文件操作.删除文件((new File(mod.jsPath)).getParent());
                moduleListContainer.removeView(moduleItem);
                Toast.makeText(getContext(), 
                    mod.name + getString(R.string.module_delete_success), 
                    Toast.LENGTH_SHORT).show();
            });
            moduleListContainer.addView(moduleItem);
        }
    }
}