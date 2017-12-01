package com.lifesensegroup.carin.model;

import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;

import java.util.Locale;

/**
 * Created by Enric Mayas Márquez on 29/03/16.
 * Copyright (C) 2016 Zinc
 */
public class App extends Application {

    private static Context mContext;

    @Override
    public void onCreate() {
        super.onCreate();
        mContext = this;

        // FRA: Trying to set english as the only language
        Configuration config = new Configuration();
        config.locale = new Locale("en");
        getBaseContext().getResources().updateConfiguration(config,getBaseContext().getResources().getDisplayMetrics());
    }

    public static Context getContext(){
        return mContext;
    }
}
