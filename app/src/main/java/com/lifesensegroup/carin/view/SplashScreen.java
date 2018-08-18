package com.lifesensegroup.carin.view;


import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;

import com.crashlytics.android.Crashlytics;
import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.manager.DBManager;
import com.lifesensegroup.carin.manager.SettingsManager;
import com.lifesensegroup.carin.util.Setting;
import com.lifesensegroup.carin.util.Utils;

import io.fabric.sdk.android.Fabric;

public class SplashScreen extends AppCompatActivity {

    private static final String TAG = "SplashScreen";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Fabric.with(this, new Crashlytics());
        setContentView(R.layout.activity_splash_screen);

        Thread timerThread = new Thread(){
            public void run(){
                try {
                    // I remove all the logs, otherwise I would get tons of logs in the aws db, because they weren't deleted in the version before
                    if(SettingsManager.getInstance().get(Setting.DateType.LastTimeDidSendLogs) == null){
                        DBManager.instance.deleteAllLogs();
                    }
                    // I create log for app_installed or app_updated, if necessary
                    if(!Utils.INSTANCE.checkIfAppFirstTimeInstalled()){
                        Utils.INSTANCE.checkIfAppUpdated();
                    }

                    sleep(2000);
                } catch(InterruptedException e){
                    e.printStackTrace();
                } finally {
                    Intent i;
                    if(SettingsManager.getInstance().get(Setting.BooleanType.IsFirstUse)) {
                        i = new Intent(SplashScreen.this, IntroActivity.class);
                    } else {
                        i = new Intent(SplashScreen.this, Home.class);
                    }
                    startActivity(i);
                }
            }
        };
        timerThread.start();
    }

    @Override
    protected void onPause() {
        super.onPause();
        finish();
    }
}