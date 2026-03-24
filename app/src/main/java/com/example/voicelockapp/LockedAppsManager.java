package com.example.voicelockapp;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class LockedAppsManager {
    private static final String PREFS = "locked_apps_prefs";
    private static final String KEY_APPS = "locked_apps";
    private SharedPreferences prefs;

    public LockedAppsManager(Context ctx) {
        prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void setLockedApps(Set<String> apps) {
        prefs.edit().putStringSet(KEY_APPS, apps).apply();
    }

    public Set<String> getLockedApps() {
        return prefs.getStringSet(KEY_APPS, new HashSet<>());
    }

    public void addApp(String packageName) {
        Set<String> apps = getLockedApps();
        apps.add(packageName);
        setLockedApps(apps);
    }

    public void removeApp(String packageName) {
        Set<String> apps = getLockedApps();
        apps.remove(packageName);
        setLockedApps(apps);
    }

    public boolean isAppLocked(String packageName) {
        return getLockedApps().contains(packageName);
    }
}
