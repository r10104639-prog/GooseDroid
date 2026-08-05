package com.cfks.goosedroid.mod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ModManager {
    public static class Mod {
        public String name;
        public String author;
        public String uuid;
        public String jsPath;
        public boolean enable = false;

        public Mod(String name, String author, String uuid, String jsPath) {
            this.name = name;
            this.author = author;
            this.uuid = uuid;
            this.jsPath = jsPath;
        }
    }

    private static List<Mod> mods = new ArrayList<>();

    public static void addMod(Mod mod) {
        if (mod != null) {
            mods.add(mod);
        }
    }

    public static void removeMod(String uuid) {
        if (uuid == null) {
            return;
        }
        Iterator<Mod> iterator = mods.iterator();
        while (iterator.hasNext()) {
            Mod mod = iterator.next();
            if (uuid.equals(mod.uuid)) {
                iterator.remove();
                break;
            }
        }
    }

    public static Mod getMod(String uuid) {
        if (uuid == null) {
            return null;
        }
        for (Mod mod : mods) {
            if (uuid.equals(mod.uuid)) {
                return mod;
            }
        }
        return null;
    }

    public static List<Mod> getAllMods() {
        return new ArrayList<>(mods);
    }

    public static void clearMods() {
        mods.clear();
    }

    public static int getModCount() {
        return mods.size();
    }

    public static boolean containsMod(String uuid) {
        return getMod(uuid) != null;
    }
    
    public static void updateMod(Mod mod) {
        if (mod == null || mod.uuid == null) {
            return;
        }
        for (int i = 0; i < mods.size(); i++) {
            Mod existing = mods.get(i);
            if (mod.uuid.equals(existing.uuid)) {
                mods.set(i, mod);
                break;
            }
        }
    }
}