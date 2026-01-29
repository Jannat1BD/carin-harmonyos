package com.lifesensegroup.carin.model

import android.app.Application
import android.content.Context
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.*
import com.lifesensegroup.carin.util.ObjectBoxManager
import com.lifesensegroup.carin.util.OtherMigrationsManager
import com.lifesensegroup.carin.util.Testing
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.manager.VideoDownloadManager

class Appl : Application() {

    init {
        instance = this
    }

    companion object {
        private lateinit var instance: Appl

        @JvmStatic
        fun context(): Context {
            return instance
        }
    }

    override fun onCreate() {
        super.onCreate()

        //// Initialize ObjectBox first
        ObjectBoxManager.init(this)
        // Initialize VideoDownloadManager
        VideoDownloadManager.initialize()
        //// Initializations
        val settings = SettingsManager.instance
        if (Utils.sharedPreferencesFileDoesExist()) {
            settings.migrate()
        } else {
            settings.set(Setting.IntType.SETTINGS_VERSION, SettingsManager.VERSION)
        }

        // Init manager classes
        ProfileManager()
        ProfileManager.instance.initPrefs()
        ProfileManager.instance.migrate()

        // Use singleton instance instead of constructor
        CycleManager.instance
        VideoDownloadManager()
        ProgressManager.instance

        SensorManager.createInstance()

        Utils.createUUIDIfNecessary()

        if (Testing.FAKE_TEST_SENSOR && SettingsManager.instance.get(Setting.StringType.SensorName).isBlank()) {
            SettingsManager.instance.set(Setting.StringType.SensorName, "TEST SENSOR")
            SettingsManager.instance.set(Setting.StringType.SensorAddress, "TE:ST:SE:NS:OR:XD")
        }

        // Run migrations/fixes
        OtherMigrationsManager.fixLeaksEndDateIfNeeded()
    }

    override fun onTerminate() {
        super.onTerminate()
    }
}
