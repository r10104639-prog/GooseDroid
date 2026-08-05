package com.cfks.goosedroid.goose;

import com.cfks.goosedroid.goose.GooseDesktop.TheGoose;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import jiesheng.转换操作;

public class GooseConfig {
    private static boolean enableMods = false;
    private static boolean silenceSounds = false;
    private static boolean taskCanAttackMouse = true;
    private static boolean attackRandomly = false;
    private static boolean useCustomColors = false;
    private static boolean showShadow = true;
    private static String gooseDefaultWhite = "#ffffffff";
    private static String gooseDefaultOrange = "#ffffa500";
    private static String gooseDefaultOutline = "#ffd3d3d3";
    private static int minWanderingTimeSeconds = 20;
    private static int maxWanderingTimeSeconds = 40;
    private static int firstWanderTimeSeconds = 20;
    private static double drawSize = 1.0;

    public static void loadFromIni(File iniFile) {
        try {
            BufferedReader reader = new BufferedReader(new FileReader(iniFile));
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith(";") || line.startsWith("#")) continue;
                if (!line.contains("=")) continue;
                String[] parts = line.split("=", 2);
                String key = parts[0].trim();
                String value = parts[1].trim();
                if ((value.startsWith("\"") && value.endsWith("\"")) || (value.startsWith("'") && value.endsWith("'"))) {
                    value = value.substring(1, value.length() - 1);
                }
                switch (key) {
                    case "EnableMods": enableMods = Boolean.parseBoolean(value); break;
                    case "SilenceSounds": silenceSounds = Boolean.parseBoolean(value); break;
                    case "Task_CanAttackMouse": taskCanAttackMouse = Boolean.parseBoolean(value); break;
                    case "AttackRandomly": attackRandomly = Boolean.parseBoolean(value); break;
                    case "UseCustomColors": useCustomColors = Boolean.parseBoolean(value); break;
                    case "ShowShadow": showShadow = Boolean.parseBoolean(value); break;
                    case "GooseDefaultWhite": gooseDefaultWhite = value; break;
                    case "GooseDefaultOrange": gooseDefaultOrange = value; break;
                    case "GooseDefaultOutline": gooseDefaultOutline = value; break;
                    case "MinWanderingTimeSeconds": minWanderingTimeSeconds = Integer.parseInt(value); break;
                    case "MaxWanderingTimeSeconds": maxWanderingTimeSeconds = Integer.parseInt(value); break;
                    case "FirstWanderTimeSeconds": firstWanderTimeSeconds = Integer.parseInt(value); break;
                    case "DrawSize": drawSize = Double.parseDouble(value); break;
                }
            }
            reader.close();
            //赋值
            TheGoose.setShowShadow(GooseConfig.isShowShadow());
            if(GooseConfig.isUseCustomColors()){
                TheGoose.BodyColor = 转换操作.转换颜色(GooseConfig.getGooseDefaultWhite());
                TheGoose.FootColor = 转换操作.转换颜色(GooseConfig.getGooseDefaultOrange());
                TheGoose.MouthColor = 转换操作.转换颜色(GooseConfig.getGooseDefaultOrange());
                TheGoose.OutLineColor = 转换操作.转换颜色(GooseConfig.getGooseDefaultOutline());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void saveToIni(File iniFile) {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(iniFile));
            writer.write("EnableMods=" + enableMods); writer.newLine();
            writer.write("SilenceSounds=" + silenceSounds); writer.newLine();
            writer.write("Task_CanAttackMouse=" + taskCanAttackMouse); writer.newLine();
            writer.write("AttackRandomly=" + attackRandomly); writer.newLine();
            writer.write("UseCustomColors=" + useCustomColors); writer.newLine();
            writer.write("ShowShadow=" + showShadow); writer.newLine();
            writer.write("GooseDefaultWhite=" + gooseDefaultWhite); writer.newLine();
            writer.write("GooseDefaultOrange=" + gooseDefaultOrange); writer.newLine();
            writer.write("GooseDefaultOutline=" + gooseDefaultOutline); writer.newLine();
            writer.write("MinWanderingTimeSeconds=" + minWanderingTimeSeconds); writer.newLine();
            writer.write("MaxWanderingTimeSeconds=" + maxWanderingTimeSeconds); writer.newLine();
            writer.write("FirstWanderTimeSeconds=" + firstWanderTimeSeconds); writer.newLine();
            writer.write("DrawSize=" + drawSize);
            writer.close();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean isEnableMods() { return enableMods; }
    public static void setEnableMods(boolean enableMods) { GooseConfig.enableMods = enableMods; }
    public static boolean isSilenceSounds() { return silenceSounds; }
    public static void setSilenceSounds(boolean silenceSounds) { GooseConfig.silenceSounds = silenceSounds; }
    public static boolean isTaskCanAttackMouse() { return taskCanAttackMouse; }
    public static void setTaskCanAttackMouse(boolean taskCanAttackMouse) { GooseConfig.taskCanAttackMouse = taskCanAttackMouse; }
    public static boolean isAttackRandomly() { return attackRandomly; }
    public static void setAttackRandomly(boolean attackRandomly) { GooseConfig.attackRandomly = attackRandomly; }
    public static boolean isUseCustomColors() { return useCustomColors; }
    public static void setUseCustomColors(boolean useCustomColors) { GooseConfig.useCustomColors = useCustomColors; }
    public static boolean isShowShadow() { return showShadow; }
    public static void setShowShadow(boolean showShadow) { GooseConfig.showShadow = showShadow; }
    public static String getGooseDefaultWhite() { return gooseDefaultWhite; }
    public static void setGooseDefaultWhite(String gooseDefaultWhite) { GooseConfig.gooseDefaultWhite = gooseDefaultWhite; }
    public static String getGooseDefaultOrange() { return gooseDefaultOrange; }
    public static void setGooseDefaultOrange(String gooseDefaultOrange) { GooseConfig.gooseDefaultOrange = gooseDefaultOrange; }
    public static String getGooseDefaultOutline() { return gooseDefaultOutline; }
    public static void setGooseDefaultOutline(String gooseDefaultOutline) { GooseConfig.gooseDefaultOutline = gooseDefaultOutline; }
    public static int getMinWanderingTimeSeconds() { return minWanderingTimeSeconds; }
    public static void setMinWanderingTimeSeconds(int minWanderingTimeSeconds) { GooseConfig.minWanderingTimeSeconds = minWanderingTimeSeconds; }
    public static int getMaxWanderingTimeSeconds() { return maxWanderingTimeSeconds; }
    public static void setMaxWanderingTimeSeconds(int maxWanderingTimeSeconds) { GooseConfig.maxWanderingTimeSeconds = maxWanderingTimeSeconds; }
    public static int getFirstWanderTimeSeconds() { return firstWanderTimeSeconds; }
    public static void setFirstWanderTimeSeconds(int firstWanderTimeSeconds) { GooseConfig.firstWanderTimeSeconds = firstWanderTimeSeconds; }
    public static double getDrawSize() { return drawSize; }
    public static void setDrawSize(double drawSize) { GooseConfig.drawSize = drawSize; }
}