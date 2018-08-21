/*
 * Created by Francesco Narese on 08/06/18 16:38
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 08/06/18 16:38
 */

package com.lifesensegroup.carin.model

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import com.lifesensegroup.carin.manager.*
import com.lifesensegroup.carin.util.MyRealmMigration
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.view.PersonalisedVideo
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

        Realm.init(this)
        val realmConfiguration = RealmConfiguration.Builder()
                .schemaVersion(2)
                .migration(MyRealmMigration())
                .build()
        Realm.setDefaultConfiguration(realmConfiguration)



        //// Initializations
        //SettingsManager.getInstance().initPrefs(this)
        SettingsManager()
        SettingsManager.instance.migrate()
        ProfileManager()
        ProfileManager.instance.initPrefs()
        DBManager()
        CycleManager()
        PersonalisedVideo()
        DataManager()
        ////

        Utils.createUUIDIfNecessary()

        val config = Configuration()
        config.setLocale(Locale.ENGLISH)
        createConfigurationContext(config)
    }

    override fun onTerminate() {
        super.onTerminate()
        Realm.getDefaultInstance().close()
    }
}