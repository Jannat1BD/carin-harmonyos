/*
 * Created by Francesco Narese on 08/06/18 16:38
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 08/06/18 16:38
 */

package com.lifesensegroup.carin.model

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.preference.PreferenceManager
import android.util.Log
import com.crashlytics.android.Crashlytics
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.*
import com.lifesensegroup.carin.util.MyRealmMigration
import com.lifesensegroup.carin.util.Utils
import io.fabric.sdk.android.Fabric
import io.realm.Realm
import io.realm.RealmConfiguration
import java.util.*

class App : Application() {

    init {
        instance = this
    }

    companion object {
        private lateinit var instance: App

        @JvmStatic
        fun context() : Context {
            return instance
        }
    }

    override fun onCreate() {
        super.onCreate()
        Fabric.with(this, Crashlytics())
        Realm.init(this)
        val realmConfiguration = RealmConfiguration.Builder()
                .schemaVersion(3)
                .migration(MyRealmMigration())
                .build()
        Realm.setDefaultConfiguration(realmConfiguration)

        //// Initializations
        if (Utils.sharedPreferencesFileDoesExist()){
            SettingsManager()
            SettingsManager.instance.migrate()
        } else {
            SettingsManager()
            SettingsManager.instance.set(Setting.IntType.SETTINGS_VERSION, SettingsManager.VERSION)
        }
        ProfileManager()
        ProfileManager.instance.initPrefs()
        ProfileManager.instance.migrate()
        DBManager()
        CycleManager()
        DataManager()

        Utils.FilesLocalization.setAllLocalizedFiles()

        Utils.createUUIDIfNecessary()

        /*
        val config = Configuration()
        config.setLocale(Locale("fr"))
        resources.updateConfiguration(config, resources.displayMetrics)
        */
        //createConfigurationContext(config)
    }

    override fun onTerminate() {
        super.onTerminate()
        Realm.getDefaultInstance().close()
    }
}