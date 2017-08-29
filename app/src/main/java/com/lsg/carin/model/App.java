package com.lsg.carin.model;

import android.app.Application;
import android.content.Context;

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
    }

    public static Context getContext(){
        return mContext;
    }
}
