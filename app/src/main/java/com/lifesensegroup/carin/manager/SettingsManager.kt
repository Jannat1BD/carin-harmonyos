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
import com.lifesensegroup.carin.enumeration.Question
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.util.Utils
import java.util.*

class SettingsManager {

    //private val USER_SETTINGS = "com.lifesensegroup.carin.usersettings"

    private var prefs: SharedPreferences
    private var editor: SharedPreferences.Editor

    companion object {
        @JvmStatic
        val instance = SettingsManager()
        val VERSION = 4
    }

    init {
        prefs = PreferenceManager.getDefaultSharedPreferences(App.context())
        editor = prefs.edit()
        editor.apply()
    }

    fun migrate(){
        if (SettingsManager.instance.get(Setting.IntType.SETTINGS_VERSION) < 1){
            set(Setting.BooleanType.DidSendAppInstalledDBEntry, prefs.getBoolean("didSentAppInstalledLog", false))
            set(Setting.BooleanType.IsBuildingLeak, prefs.getBoolean("buildingLeak", false))
            set(Setting.BooleanType.IsBuildingDry, prefs.getBoolean("buildingDry", false))
            set(Setting.BooleanType.IsExpectingDry, prefs.getBoolean("expectingDry", false))
            set(Setting.BooleanType.HasDoneLogin, !prefs.getBoolean("firstUse", true))
            try {
                prefs.getString("lastTimeDidSendLogs", null)?.let {dateString ->
                    Utils.getDateFromString(dateString, Utils.dateFormatYMDhmz)?.let { date ->
                        set(Setting.DateType.LastTimeDidSendLogs, date)
                    }
                } ?: set(Setting.DateType.LastTimeDidSendLogs, Date())
            } catch (e: ClassCastException){
                Log.e("Error", e.toString())
            }
        }
        if (SettingsManager.instance.get(Setting.IntType.SETTINGS_VERSION) < 3) {
            set(Setting.BooleanType.HasDoneLogin, !prefs.getBoolean("isFirstUse", true))
        }
        if (SettingsManager.instance.get(Setting.IntType.SETTINGS_VERSION) < 4) {
            set(Question.Birthday, prefs.getInt("age", 0) != 0)
            set(Question.Weight, prefs.getInt("weight", 0) != 0)
            set(Question.LeakPeriod, prefs.getString("urineLossPeriod", "") != "")
        }

        SettingsManager.instance.set(Setting.IntType.SETTINGS_VERSION, VERSION)
    }

    //// SET
    fun set(type: Setting.IntType, value: Int){
        editor.putInt(type.value, value)
        editor.apply()
    }

    fun set(type: Setting.StringType, value: String){
        editor.putString(type.value, value)
        editor.apply()
    }

    fun set(type: Setting.BooleanType, value: Boolean){
        editor.putBoolean(type.value, value)
        editor.apply()
    }

    fun set(type: Setting.DateType, value: Date){
        editor.putLong(type.value, value.time)
        editor.apply()
    }

    //// GET
    fun get(setting: Setting.IntType) : Int {
        return try {
            prefs.getInt(setting.value, setting.default)
        } catch (e: ClassCastException){
            e.printStackTrace()
            setting.default
        }
    }

    fun get(setting: Setting.StringType) : String {
        return try { prefs.getString(setting.value, setting.default) }
        catch (e: ClassCastException){
            e.printStackTrace()
            setting.default
        }
    }

    fun get(setting: Setting.BooleanType) : Boolean {
        return try { prefs.getBoolean(setting.value, setting.default) }
        catch (e: ClassCastException){
            e.printStackTrace()
            setting.default
        }
    }

    fun get(setting: Setting.DateType) : Date? {
        return try {
            val longValue = prefs.getLong(setting.value, 0)
            if (longValue != 0L) Date(longValue) else setting.default
        } catch (e: ClassCastException){
            e.printStackTrace()
            setting.default
        }
    }

    // FIRST QUESTIONS ANSWERED
    fun set(question: Question, answered: Boolean){
        editor.putBoolean(question.settingsValue, answered)
        editor.apply()
    }

    fun get(question: Question) : Boolean {
        return try { prefs.getBoolean(question.settingsValue, false) }
        catch (e: ClassCastException){
            e.printStackTrace()
            false
        }
    }

    // ADDITIONAL METHODS
    fun increaseExpectedEvent(){
        set(Setting.IntType.ExpectedEvent, get(Setting.IntType.ExpectedEvent) + 1)
    }

    fun decreaseExpectedEvent(){
        set(Setting.IntType.ExpectedEvent, get(Setting.IntType.ExpectedEvent) - 1)
    }

    fun increaseLastCycleNumber(){
        set(Setting.IntType.LastCycleNumber, get(Setting.IntType.LastCycleNumber) + 1)
    }

    fun decreaseLastCycleNumber(){
        set(Setting.IntType.LastCycleNumber, get(Setting.IntType.LastCycleNumber) - 1)
    }
}