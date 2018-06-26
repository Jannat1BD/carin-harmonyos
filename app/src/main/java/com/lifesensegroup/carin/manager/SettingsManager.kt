/*
 * Created by Francesco Narese on 20/06/18 16:31
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 20/06/18 16:31
 */

package com.lifesensegroup.carin.manager

import android.content.SharedPreferences
import android.preference.PreferenceManager
import com.lifesensegroup.carin.model.App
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
        if (getIntFor(SettingType.SETTINGS_VERSION) < 1){
            set(SettingType.DidSendAppInstalledDBEntry, prefs.getBoolean("didSentAppInstalledLog", false))
            set(SettingType.IsBuildingLeak, prefs.getBoolean("buildingLeak", false))
            set(SettingType.IsBuildingDry, prefs.getBoolean("buildingDry", false))
            set(SettingType.IsExpectingDry, prefs.getBoolean("expectingDry", false))
            set(SettingType.IsFirstUse, prefs.getBoolean("firstUse", true))
            increaseSettingsVersion()
        }
    }

    enum class SettingType(val value: String){
        IsBuildingLeak("isBuildingLeak"), // Bool
        IsBuildingDry("isBuildingDry"), // Bool
        IsExpectingDry("isExpectingDry"), // Bool
        ExpectedEvent("expectedEvent"), // Int
        SensorName("sensorName"), // String
        SensorAddress("sensorAddress"), // String
        LastCycleNumber("lastCycleNumber"), // Int
        NotificationFilter("notificationFilter"), // Int
        Email("email"), // String
        Name("name"), // String
        IsFirstUse("isFirstUse"), // Bool
        HasEverMeasured("hasEverMeasured"), // Bool
        HasDoneFirstConfiguration("hasDoneFirstConfiguration"), // Bool
        UUID("uuid"), // String
        LastTimeDidSendLogs("lastTimeDidSendLogs"), // Date
        DidSendAppInstalledDBEntry("didSendAppInstalledDBEntry"), // Bool
        LastSavedAppBuild("lastSavedAppBuild"), // Int
        FavouriteLiquidVolumeUnit("favouriteLiquidVolumeUnit"), // Int
        /////
        SETTINGS_VERSION("settingsVersion") // Int
    }

    /////
    fun set(type: SettingType, value: Int){
        editor.putInt(type.value, value)
        editor.apply()
    }

    fun set(type: SettingType, value: Long){
        editor.putLong(type.value, value)
        editor.apply()
    }

    fun set(type: SettingType, value: String){
        editor.putString(type.value, value)
        editor.apply()
    }

    fun set(type: SettingType, value: Boolean){
        editor.putBoolean(type.value, value)
        editor.apply()
    }

    fun set(type: SettingType, value: Date){
        editor.putLong(type.value, value.time)
    }

    //// I have to set double functions because of the Java classes (where I can't avoid the default arg defValue)
    fun getIntFor(type: SettingType) : Int {
        return prefs.getInt(type.value, 0)
    }

    fun getLongFor(type: SettingType) : Long {
        return prefs.getLong(type.value, 0L)
    }

    fun getStringFor(type: SettingType) : String {
        return prefs.getString(type.value, "")
    }

    fun getBooleanFor(type: SettingType) : Boolean {
        return prefs.getBoolean(type.value, false)
    }

    ////
    fun getIntFor(type: SettingType, defValue: Int = 0) : Int {
        return prefs.getInt(type.value, defValue)
    }

    fun getLongFor(type: SettingType, defValue: Long = 0L) : Long {
        return prefs.getLong(type.value, defValue)
    }

    fun getStringFor(type: SettingType, defValue: String = "") : String {
        return prefs.getString(type.value, defValue)
    }

    fun getBooleanFor(type: SettingType, defValue: Boolean = false) : Boolean {
        return prefs.getBoolean(type.value, defValue)
    }

    fun getDateFor(type: SettingType) : Date? {
        val longValue = getLongFor(type)
        return if (longValue != 0L) Date(longValue) else null
    }
    /////

    fun increaseExpectedEvent(){
        editor.putInt(SettingType.ExpectedEvent.value, getIntFor(SettingType.ExpectedEvent) + 1)
        editor.apply()
    }

    fun decreaseExpectedEvent(){
        editor.putInt(SettingType.ExpectedEvent.value, getIntFor(SettingType.ExpectedEvent) - 1)
        editor.apply()
    }

    fun increaseLastCycleNumber(){
        editor.putInt(SettingType.LastCycleNumber.value, getIntFor(SettingType.LastCycleNumber) + 1)
        editor.apply()
    }

    fun decreaseLastCycleNumber(){
        editor.putInt(SettingType.LastCycleNumber.value, getIntFor(SettingType.LastCycleNumber) - 1)
        editor.apply()
    }

    fun increaseSettingsVersion(){
        editor.putInt(SettingType.SETTINGS_VERSION.value, getIntFor(SettingType.SETTINGS_VERSION) + 1)
        editor.apply()
    }
}