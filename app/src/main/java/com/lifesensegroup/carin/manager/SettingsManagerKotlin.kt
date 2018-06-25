/*
 * Created by Francesco Narese on 20/06/18 16:31
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 20/06/18 16:31
 */

package com.lifesensegroup.carin.manager

import android.annotation.SuppressLint
import android.content.SharedPreferences
import android.preference.PreferenceManager
import com.lifesensegroup.carin.model.App

class SettingsManagerKotlin {

    //private val USER_SETTINGS = "com.lifesensegroup.carin.usersettings"

    private lateinit var prefs: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor

    companion object {
        val instance = SettingsManagerKotlin()
    }

    init {
        prefs = PreferenceManager.getDefaultSharedPreferences(App.context())
        editor = prefs.edit()
        editor.apply()
    }

    fun migrate(){
        if (getIntFor(SettingType.SETTINGS_VERSION) < 1){
            set(SettingType.DidSendAppInstalledDBEntry, prefs.getBoolean("didSentAppInstalledLog", false))
        }
        increaseSettingsVersion()
    }

    enum class SettingType(val value: String){
        BuildingLeak("buildingLeak"),
        BuildingDry("buildingDry"),
        ExpectingDry("expectingDry"),
        ExpectedEvent("expectedEvent"),
        SensorName("sensorName"),
        SensorAddress("sensorAddress"),
        LastCycleNumber("lastCycleNumber"),
        NotificationFilter("notificationFilter"),
        Email("email"),
        Name("name"),
        FirstUse("firstUse"),
        EverMeasured("hasEverMeasured"),
        HasDoneFirstConfiguration("hasDoneFirstConfiguration"),
        UUID("uuid"),
        LastTimeDidSendLogs("lastTimeDidSendLogs"),
        DidSendAppInstalledDBEntry("didSendAppInstalledDBEntry"),
        LastSavedAppBuild("lastSavedAppBuild"),
        FavouriteLiquidVolumeUnit("favouriteLiquidVolumeUnit"),
        //
        SETTINGS_VERSION("settingsVersion")
    }

    /////
    fun set(type: SettingType, value: Int){
        editor.putInt(type.value, value)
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

    fun getIntFor(type: SettingType) : Int {
        return prefs.getInt(type.value, 0)
    }

    fun getStringFor(type: SettingType) : String {
        return prefs.getString(type.value, "")
    }

    fun getBooleanFor(type: SettingType) : Boolean {
        return prefs.getBoolean(type.value, false)
    }
    /////

    fun increaseExpectedEvent(){
        editor.putInt(SettingType.ExpectedEvent.value, getIntFor(SettingType.ExpectedEvent) + 1)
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