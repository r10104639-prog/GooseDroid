package com.cfks.goosedroid.fragment;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.cfks.goosedroid.MainActivity;
import com.cfks.goosedroid.goose.GooseConfig;
import com.cfks.goosedroid.goose.GooseDesktop.TheGoose;
import com.cfks.goosedroid.utils.LanguageHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.cfks.goosedroid.R;
import java.io.File;
import jiesheng.应用操作;
import jiesheng.转换操作;

public class SettingsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        SwitchMaterial swMute = view.findViewById(R.id.sw_mute);
        SwitchMaterial swMouseAttack = view.findViewById(R.id.sw_mouse_attack);
        SwitchMaterial swRandomAttack = view.findViewById(R.id.sw_random_attack);
        SwitchMaterial swCustomColor = view.findViewById(R.id.sw_custom_color);
        SwitchMaterial swShowShadow = view.findViewById(R.id.sw_show_shadow);

        TextInputEditText etDefaultWhite = view.findViewById(R.id.et_default_white);
        TextInputEditText etDefaultOrange = view.findViewById(R.id.et_default_orange);
        TextInputEditText etDefaultStroke = view.findViewById(R.id.et_default_stroke);
        TextInputEditText etMinInterval = view.findViewById(R.id.et_min_interval);
        TextInputEditText etMaxInterval = view.findViewById(R.id.et_max_interval);
        TextInputEditText etFirstTime = view.findViewById(R.id.et_first_time);
        TextInputEditText etRenderSize = view.findViewById(R.id.et_render_size);

        MaterialButton btnLanguage = view.findViewById(R.id.btn_language);
        MaterialButton btnCheckUpdate = view.findViewById(R.id.btn_check_update);
        MaterialButton btnAbout = view.findViewById(R.id.btn_about);

        swMute.setChecked(GooseConfig.isSilenceSounds());
        swMouseAttack.setChecked(GooseConfig.isTaskCanAttackMouse());
        swRandomAttack.setChecked(GooseConfig.isAttackRandomly());
        swCustomColor.setChecked(GooseConfig.isUseCustomColors());
        swShowShadow.setChecked(GooseConfig.isShowShadow());

        etDefaultWhite.setText(GooseConfig.getGooseDefaultWhite());
        etDefaultOrange.setText(GooseConfig.getGooseDefaultOrange());
        etDefaultStroke.setText(GooseConfig.getGooseDefaultOutline());
        etMinInterval.setText(String.valueOf(GooseConfig.getMinWanderingTimeSeconds()));
        etMaxInterval.setText(String.valueOf(GooseConfig.getMaxWanderingTimeSeconds()));
        etFirstTime.setText(String.valueOf(GooseConfig.getFirstWanderTimeSeconds()));
        etRenderSize.setText(String.valueOf(GooseConfig.getDrawSize()));

        swMute.setOnCheckedChangeListener((buttonView, isChecked) -> {
            GooseConfig.setSilenceSounds(isChecked);
            saveConfig();
        });
        swMouseAttack.setOnCheckedChangeListener((buttonView, isChecked) -> {
            GooseConfig.setTaskCanAttackMouse(isChecked);
            saveConfig();
        });
        swRandomAttack.setOnCheckedChangeListener((buttonView, isChecked) -> {
            GooseConfig.setAttackRandomly(isChecked);
            saveConfig();
        });
        swCustomColor.setOnCheckedChangeListener((buttonView, isChecked) -> {
            GooseConfig.setUseCustomColors(isChecked);
            saveConfig();
        });
        swShowShadow.setOnCheckedChangeListener((buttonView, isChecked) -> {
            GooseConfig.setShowShadow(isChecked);
            saveConfig();
        });

        etDefaultWhite.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                GooseConfig.setGooseDefaultWhite(s.toString());
                saveConfig();
            }
        });
        etDefaultOrange.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                GooseConfig.setGooseDefaultOrange(s.toString());
                saveConfig();
            }
        });
        etDefaultStroke.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                GooseConfig.setGooseDefaultOutline(s.toString());
                saveConfig();
            }
        });
        etMinInterval.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (!s.toString().isEmpty()) {
                    try {
                        GooseConfig.setMinWanderingTimeSeconds(Integer.parseInt(s.toString()));
                        saveConfig();
                    } catch (NumberFormatException ignored) {}
                }
            }
        });
        etMaxInterval.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (!s.toString().isEmpty()) {
                    try {
                        GooseConfig.setMaxWanderingTimeSeconds(Integer.parseInt(s.toString()));
                        saveConfig();
                    } catch (NumberFormatException ignored) {}
                }
            }
        });
        etFirstTime.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (!s.toString().isEmpty()) {
                    try {
                        GooseConfig.setFirstWanderTimeSeconds(Integer.parseInt(s.toString()));
                        saveConfig();
                    } catch (NumberFormatException ignored) {}
                }
            }
        });
        etRenderSize.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (!s.toString().isEmpty()) {
                    try {
                        GooseConfig.setDrawSize(Double.parseDouble(s.toString()));
                        saveConfig();
                    } catch (NumberFormatException ignored) {}
                }
            }
        });

        btnLanguage.setOnClickListener(v -> LanguageHelper.showLanguageDialog(getActivity()));

        btnCheckUpdate.setOnClickListener(v -> checkUpdate());

        btnAbout.setOnClickListener(v -> new MaterialAlertDialogBuilder(getActivity())
                .setTitle(getString(R.string.about_title))
                .setMessage(getString(R.string.about_content))
                .setPositiveButton(android.R.string.ok, null)
                .show());

        return view;
    }

    private void saveConfig() {
        GooseConfig.saveToIni(new File(MainActivity.rootPath, "config.ini"));
        TheGoose.setShowShadow(GooseConfig.isShowShadow());
        if(GooseConfig.isUseCustomColors()){
            TheGoose.BodyColor = 转换操作.转换颜色(GooseConfig.getGooseDefaultWhite());
            TheGoose.FootColor = 转换操作.转换颜色(GooseConfig.getGooseDefaultOrange());
            TheGoose.MouthColor = 转换操作.转换颜色(GooseConfig.getGooseDefaultOrange());
            TheGoose.OutLineColor = 转换操作.转换颜色(GooseConfig.getGooseDefaultOutline());
        }
    }

    private int getAppVersionCode() {
        try {
            android.content.pm.PackageInfo packageInfo = getActivity().getPackageManager().getPackageInfo(getActivity().getPackageName(), 0);
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                return (int) packageInfo.getLongVersionCode();
            } else {
                return packageInfo.versionCode;
            }
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return 0;
        }
    }

    private void checkUpdate() {
        应用操作.弹出提示(getActivity(), getString(R.string.checking_update));
        int currentVersion = getAppVersionCode();
        new Thread(() -> {
            try {
                java.net.URL url = new java.net.URL("https://codeberg.org/api/v1/repos/caofangkuai/GooseDroid/releases");
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                reader.close();
                conn.disconnect();
                org.json.JSONArray jsonArray = new org.json.JSONArray(sb.toString());
                org.json.JSONObject firstRelease = jsonArray.getJSONObject(0);
                String tagName = firstRelease.getString("tag_name");
                String versionStr = tagName.substring(tagName.indexOf("(") + 1, tagName.indexOf(")"));
                int latestVersion = Integer.parseInt(versionStr.replaceAll("[^0-9]", ""));
                if (latestVersion > currentVersion) {
                    String name = firstRelease.getString("name");
                    String body = firstRelease.getString("body");
                    String urlStr = firstRelease.getString("html_url");
                    android.app.Activity activity = getActivity();
                    activity.runOnUiThread(() -> new MaterialAlertDialogBuilder(activity)
                            .setTitle(getString(R.string.update_found_title, name))
                            .setMessage(body)
                            .setPositiveButton(getString(R.string.confirm), null)
                            .setNegativeButton(getString(R.string.jump_to_page), (dialog, which) -> 应用操作.打开Uri(activity, urlStr))
                            .show());
                } else {
                    android.app.Activity activity = getActivity();
                    activity.runOnUiThread(() -> Toast.makeText(activity, getString(R.string.already_latest_version), Toast.LENGTH_SHORT).show());
                }
            } catch (Exception e) {
                android.app.Activity activity = getActivity();
                activity.runOnUiThread(() -> Toast.makeText(activity, getString(R.string.update_check_failed), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}