package com.lifesensegroup.carin.manager;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

public class ProfileManagerJava {

    private static ProfileManagerJava ourInstance = new ProfileManagerJava();

    public static ProfileManagerJava getInstance() {
        return ourInstance;
    }

    private ProfileManagerJava() {}

    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;

    @SuppressLint("CommitPrefEdits")
    public void initPrefs(Context applicationContext){
        prefs = PreferenceManager.getDefaultSharedPreferences(applicationContext);
        editor = prefs.edit();
    }

    public void set(int value){
        editor.putInt("ciao", value);
        editor.apply();
    }
}
