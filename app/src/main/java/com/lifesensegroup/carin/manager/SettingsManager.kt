package com.lifesensegroup.carin.manager

import android.content.SharedPreferences
import android.preference.PreferenceManager
import android.util.Log
import com.lifesensegroup.carin.model.Appl
import com.lifesensegroup.carin.enumeration.Question
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.util.Utils
import java.util.*

class SettingsManager private constructor() {

    private val prefs: SharedPreferences =
        PreferenceManager.getDefaultSharedPreferences(Appl.context())

    private val editor: SharedPreferences.Editor = prefs.edit()

    companion object {
        @JvmStatic
        val instance: SettingsManager by lazy { SettingsManager() }
        const val VERSION = 5
    }

    fun migrate() {
        val currentVersion = get(Setting.IntType.SETTINGS_VERSION)

        if (currentVersion < 1) {
            set(Setting.BooleanType.DidSendAppInstalledDBEntry, prefs.getBoolean("didSentAppInstalledLog", false))
            set(Setting.BooleanType.IsBuildingLeak, prefs.getBoolean("buildingLeak", false))
            set(Setting.BooleanType.IsBuildingDry, prefs.getBoolean("buildingDry", false))
            set(Setting.BooleanType.IsExpectingDry, prefs.getBoolean("expectingDry", false))
            set(Setting.BooleanType.HasDoneLogin, !prefs.getBoolean("firstUse", true))

            try {
                val lastTimeString: String? = prefs.getString("lastTimeDidSendLogs", null)
                val parsedDate: Date? = lastTimeString?.let {
                    Utils.getDateFromString(it, Utils.dateFormatYMDhmz)
                }
                set(Setting.DateType.LastTimeDidSendLogs, parsedDate ?: Date())
            } catch (e: ClassCastException) {
                Log.e("SettingsManager", "Error parsing lastTimeDidSendLogs", e)
                set(Setting.DateType.LastTimeDidSendLogs, Date())
            }
        }

        if (currentVersion < 3) {
            set(Setting.BooleanType.HasDoneLogin, !prefs.getBoolean("isFirstUse", true))
        }

        if (currentVersion < 4) {
            if (get(Setting.IntType.FavouriteLiquidVolumeUnit) == 2) {
                set(Setting.IntType.FavouriteLiquidVolumeUnit, 1)
            }
        }

        if (currentVersion < 5) {
            listOf(
                "dailyNotificationsJsonUri",
                "measureDayNotificationsJsonUri",
                "exercisesStandardJsonUri",
                "exercisesPersonalizedJsonUri",
                "tutorialsJsonUri"
            ).forEach { editor.remove(it).apply() }
        }

        set(Setting.IntType.SETTINGS_VERSION, VERSION)
    }

    //// SET
    fun set(type: Setting.IntType, value: Int) {
        editor.putInt(type.value, value).apply()
    }

    fun set(type: Setting.StringType, value: String) {
        editor.putString(type.value, value).apply()
    }

    fun set(type: Setting.BooleanType, value: Boolean) {
        editor.putBoolean(type.value, value).apply()
    }

    fun set(type: Setting.DateType, value: Date) {
        editor.putLong(type.value, value.time).apply()
    }

    //// GET
    fun get(setting: Setting.IntType): Int =
        runCatching { prefs.getInt(setting.value, setting.default) }
            .getOrElse { setting.default }

    fun get(setting: Setting.StringType): String =
        runCatching { prefs.getString(setting.value, setting.default) ?: "" }
            .getOrElse { setting.default }

    fun get(setting: Setting.BooleanType): Boolean =
        runCatching { prefs.getBoolean(setting.value, setting.default) }
            .getOrElse { setting.default }

    fun get(setting: Setting.DateType): Date? =
        runCatching {
            val longValue = prefs.getLong(setting.value, 0)
            if (longValue != 0L) Date(longValue) else setting.default
        }.getOrElse { setting.default }

    // FIRST QUESTIONS ANSWERED
    fun set(question: Question, answered: Boolean) {
        editor.putBoolean(question.settingsValue, answered).apply()
    }

    fun get(question: Question): Boolean =
        runCatching { prefs.getBoolean(question.settingsValue, false) }
            .getOrElse { false }

    // ADDITIONAL METHODS
    fun increaseExpectedEvent() {
        set(Setting.IntType.ExpectedEvent, get(Setting.IntType.ExpectedEvent) + 1)
    }

    fun decreaseExpectedEvent() {
        set(Setting.IntType.ExpectedEvent, get(Setting.IntType.ExpectedEvent) - 1)
    }

    fun increaseLastCycleNumber() {
        set(Setting.IntType.LastCycleNumber, get(Setting.IntType.LastCycleNumber) + 1)
    }

    fun decreaseLastCycleNumber() {
        set(Setting.IntType.LastCycleNumber, get(Setting.IntType.LastCycleNumber) - 1)
    }

    // ===============================
    // SENSOR HELPER METHODS
    // ===============================
    fun saveSensorInfo(sensorName: String, sensorAddress: String) {
        set(Setting.StringType.SensorName, sensorName)
        set(Setting.StringType.SensorAddress, sensorAddress)
    }

    fun getSensorName(): String {
        return get(Setting.StringType.SensorName)
    }

    fun getSensorAddress(): String {
        return get(Setting.StringType.SensorAddress)
    }

    fun clearSensorInfo() {
        set(Setting.StringType.SensorName, "")
        set(Setting.StringType.SensorAddress, "")
    }
}
