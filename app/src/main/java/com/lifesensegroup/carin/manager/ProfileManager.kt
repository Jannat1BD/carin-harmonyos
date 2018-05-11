package com.lifesensegroup.carin.manager

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import android.preference.PreferenceManager

class ProfileManager {
    private lateinit var prefs: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor

    companion object {
        fun getInstance(): ProfileManager{
            return ProfileManager()
        }
    }

    fun areProfilePrefsInitialised(): Boolean {
        return prefs != null
    }

    @SuppressLint("CommitPrefEdits")
    fun initPrefs(applicationContext: Context) {
        prefs = PreferenceManager.getDefaultSharedPreferences(applicationContext)
        editor = prefs.edit()
    }

    enum class InfoType(val value: String) {
        Age("age"),
        Weight("weight")
    }

    fun set(value: Int, type: InfoType){
        editor.putInt(type.value, value)
        editor.commit()
    }

    fun getIntFor(type: InfoType): Int {
        return prefs.getInt(type.value, 0)
    }

    fun set(value: String, type: InfoType){
        editor.putString(type.value, value)
        editor.commit()
    }

    fun getStringFor(type: InfoType): String {
        return prefs.getString(type.value, "")
    }
}