package com.lifesensegroup.carin.manager

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences

class ProfileManager {

    private val USER_INFO_PREFS = "com.lifesensegroup.carin.userinfos"

    private lateinit var prefs: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor

    companion object {
        val instance = ProfileManager()
    }

    enum class LeakDuring {
        Sleeping,
        Sneezing,
        Exercising,
        StayingStill
    }

    @SuppressLint("CommitPrefEdits")
    fun initPrefs(applicationContext: Context) {
        prefs = applicationContext.getSharedPreferences(USER_INFO_PREFS, 0)
        editor = prefs.edit()
        editor.apply()
    }

    enum class InfoType(val value: String) {
        Age("age"),
        Weight("weight")
    }

    fun set(value: Int, type: InfoType){
        editor.putInt(type.value, value)
        editor.apply()
    }

    fun getIntFor(type: InfoType): Int {
        return prefs.getInt(type.value, 0)
    }

    fun set(value: String, type: InfoType){
        editor.putString(type.value, value)
        editor.apply()
    }

    fun getStringFor(type: InfoType): String {
        return prefs.getString(type.value, "")
    }
}