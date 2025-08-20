package com.lifesensegroup.carin.manager

import android.app.Activity
import android.util.Log
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.Setting

class DataManager {

    companion object {
        @JvmStatic
        lateinit var instance: DataManager
    }

    init {
        instance = this
    }

    // Example: store temporary runtime logs
    private val logs: MutableList<String> = mutableListOf()

    fun addLog(log: String) {
        logs.add(log)
        Log.d("DataManager", log)
    }

    fun getLogs(): List<String> = logs.toList()

    // Example: a method to get user UUID from SettingsManager
    fun getUUID(): String {
        return SettingsManager.instance.get(Setting.StringType.UUID)
    }

    // Example: gather user info without saving anywhere
    fun getUserData(): Map<String, Any?> {
        return mapOf(
            "email" to SettingsManager.instance.get(Setting.StringType.Email),
            "name" to null,
            "surname" to null,
            "country" to ProfileManager.instance.get(ProfileInfo.StringType.Country),
            "age" to ProfileManager.instance.get(ProfileInfo.IntType.Age),
            "weight" to ProfileManager.instance.get(ProfileInfo.IntType.Weight)
        )
    }

    // Optional placeholder for system info
    fun getSystemData(): Map<String, Any?> {
        return mapOf(
            "app_version_code" to 0,  // replace with BuildConfig.VERSION_CODE if needed
            "app_version_name" to "1.0"  // replace with BuildConfig.VERSION_NAME
        )
    }
}
