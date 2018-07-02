/*
 * Created by Francesco Narese on 20/06/18 16:31
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 20/06/18 16:31
 */

package com.lifesensegroup.carin.manager

import android.content.SharedPreferences
import android.preference.PreferenceManager
import android.util.Log
import com.lifesensegroup.carin.model.App
import com.lifesensegroup.carin.util.SettingType
import java.util.*

class SettingsManager {

    //private val USER_SETTINGS = "com.lifesensegroup.carin.usersettings"

    private var prefs: SharedPreferences
    private var editor: SharedPreferences.Editor

    companion object {
        @JvmStatic
        val instance = SettingsManager()
    }

    init {
        prefs = PreferenceManager.getDefaultSharedPreferences(App.context())
        editor = prefs.edit()
        editor.apply()
    }

    fun migrate(){
        if ((get(SettingType.SETTINGS_VERSION) as Int) < 1 ){
            set(SettingType.DidSendAppInstalledDBEntry, prefs.getBoolean("didSentAppInstalledLog", false))
            set(SettingType.IsBuildingLeak, prefs.getBoolean("buildingLeak", false))
            set(SettingType.IsBuildingDry, prefs.getBoolean("buildingDry", false))
            set(SettingType.IsExpectingDry, prefs.getBoolean("expectingDry", false))
            set(SettingType.IsFirstUse, prefs.getBoolean("firstUse", true))
            increaseSettingsVersion()
        }
    }

    fun set(type: SettingType, value: Any){
        when (type.type){
            Int::class.java -> editor.putInt(type.value, value as Int)
            String::class.java -> editor.putString(type.value, value as String)
            Long::class.java -> editor.putLong(type.value, value as Long)
            Date::class.java -> editor.putLong(type.value, (value as Date).time)
            Boolean::class.java -> editor.putBoolean(type.value, value as Boolean)
            else -> {
                Log.d("Set SettingType error", "Class type not valid")
                return
            }
        }
        editor.apply()
    }

    fun get(type: SettingType) : Any? {
        when (type.type){
            Int::class.java -> return prefs.getInt(type.value, type.default as Int)
            String::class.java -> return prefs.getString(type.value, type.default as String)
            Long::class.java -> return prefs.getLong(type.value, type.default as Long)
            Boolean::class.java -> return prefs.getBoolean(type.value, type.default as Boolean)
            Date::class.java -> {
                val longValue = prefs.getLong(type.value, 0)
                return if (longValue != 0L) Date(longValue) else null
            }
        }
        Log.d("Get SettingType error", "Class type not valid")
        return null
    }

    fun increaseExpectedEvent(){
        set(SettingType.ExpectedEvent, get(SettingType.ExpectedEvent) as Int + 1)
    }

    fun decreaseExpectedEvent(){
        set(SettingType.ExpectedEvent, get(SettingType.ExpectedEvent) as Int - 1)
    }

    fun increaseLastCycleNumber(){
        set(SettingType.LastCycleNumber, get(SettingType.LastCycleNumber) as Int + 1)
    }

    fun decreaseLastCycleNumber(){
        set(SettingType.LastCycleNumber, get(SettingType.LastCycleNumber) as Int - 1)
    }

    private fun increaseSettingsVersion(){
        set(SettingType.SETTINGS_VERSION, get(SettingType.SETTINGS_VERSION) as Int + 1)
    }
}