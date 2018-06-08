package com.lifesensegroup.carin.model;

import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;

import com.lifesensegroup.carin.manager.ProfileManager;
import com.lifesensegroup.carin.manager.SettingsManager;
import com.lifesensegroup.carin.util.RealmMigrations;

import java.util.Locale;

import io.realm.Realm;
import io.realm.RealmConfiguration;

/**
 * Created by Enric Mayas Márquez on 29/03/16.
 * Copyright (C) 2016 Zinc
 */
public class App extends Application {

    private static Context mContext;

    public static Context getContext(){
        return mContext;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mContext = this;

        Realm.init(this);
        RealmConfiguration realmConfiguration = new RealmConfiguration.Builder()
                .schemaVersion(2)
                .migration(new RealmMigrations())
                .build();
        Realm.setDefaultConfiguration(realmConfiguration);

        SettingsManager.getInstance().initPrefs(mContext);
        ProfileManager.Companion.getInstance().initPrefs(mContext);

        // FRA: Trying to set english as the only language
        Configuration config = new Configuration();
        config.locale = new Locale("en");
        createConfigurationContext(config);
    }
}
