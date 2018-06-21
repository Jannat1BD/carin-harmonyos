/*
 * Created by Francesco Narese on 20/06/18 16:31
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 20/06/18 16:31
 */

package com.lifesensegroup.carin.manager

import android.content.SharedPreferences

class SettingsManagerKotlin {

    private val USER_SETTINGS = "com.lifesensegroup.carin.usersettings"

    private lateinit var prefs: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor

    companion object {
        val instance = SettingsManagerKotlin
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
        //todo migrate the change
        LastTimeDidSendLog("lastTimeDidSendLog"),
        //todo migrate the change
        DidSendAppInstalledDBEntry("didSendAppInstalledDBEntry"),
        LastSavedAppBuild("lastSavedAppBuild"),
        FavouriteLiquidVolumeUnit("favouriteLiquidVolumeUnit")
    }

    /////
    fun set(value: Int, type: SettingType){
        editor.putInt(type.value, value)
        editor.apply()
    }

    fun set(value: String, type: SettingType){
        editor.putString(type.value, value)
        editor.apply()
    }

    fun set(value: Boolean, type: SettingType){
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


}