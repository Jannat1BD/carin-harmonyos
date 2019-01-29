/*
 * Created by Francesco Narese on 08/06/18 16:38
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 08/06/18 16:38
 */

package com.lifesensegroup.carin.model

import android.app.Application
import android.content.Context
import com.google.android.exoplayer2.util.Util
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.*
import com.lifesensegroup.carin.util.MyRealmMigration
import com.lifesensegroup.carin.util.Utils
import io.realm.Realm
import io.realm.RealmConfiguration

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

        val userAgent = Util.getUserAgent(App.context(), "carin")
    }

    override fun onCreate() {
        super.onCreate()

        Realm.init(this)
        val realmConfiguration = RealmConfiguration.Builder()
                .schemaVersion(6)
                .migration(MyRealmMigration())
                .build()
        Realm.setDefaultConfiguration(realmConfiguration)

        //// Initializations
        SettingsManager()
        if (Utils.sharedPreferencesFileDoesExist()){
            SettingsManager.instance.migrate()
        } else {
            SettingsManager.instance.set(Setting.IntType.SETTINGS_VERSION, SettingsManager.VERSION)
        }

        ProfileManager.instance.initPrefs()
        ProfileManager.instance.migrate()
        DBManager()
        CycleManager()
        DataManager()
        VideoDownloadManager()

        Utils.FilesLocalization.setAllLocalizedFiles()

        Utils.createUUIDIfNecessary()
    }

    override fun onTerminate() {
        super.onTerminate()
        Realm.getDefaultInstance().close()
    }
}