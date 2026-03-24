package com.example.voicelockapp;


import android.content.Context;
import android.content.SharedPreferences;


public class AppLockManager {
    private static final String PREF = "applock";
    private static final String KEY_UNLOCKED = "unlocked";
    private SharedPreferences prefs;


    public AppLockManager(Context ctx) { prefs = ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE); }
    public boolean isUnlocked() { return prefs.getBoolean(KEY_UNLOCKED, false); }
    public void setUnlocked(boolean v) { prefs.edit().putBoolean(KEY_UNLOCKED, v).apply(); }
}