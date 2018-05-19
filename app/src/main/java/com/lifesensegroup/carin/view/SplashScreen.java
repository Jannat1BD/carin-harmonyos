package com.lifesensegroup.carin.view;


import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.manager.DBManager;
import com.lifesensegroup.carin.manager.ProfileManager;
import com.lifesensegroup.carin.manager.SettingsManager;
import com.lifesensegroup.carin.util.Utils;

import java.util.UUID;

import io.realm.Realm;
import io.realm.RealmConfiguration;

public class SplashScreen extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);

        Thread timerThread = new Thread(){
            public void run(){
                try{
                    SettingsManager.getInstance().initPrefs(getApplicationContext());
                    createUUIDIfNecessary();
                    ProfileManager.Companion.getInstance().initPrefs(getApplicationContext());

                    // I remove all the logs, otherwise I would get tons of logs in the aws db, because they weren't deleted in the version before
                    if(SettingsManager.getInstance().getLastTimeDidSendLogs() == null){
                        DBManager.getInstance().deleteAllLogs();
                    }

                    // I create log for app_installed or app_updated, if necessary
                    if(!Utils.INSTANCE.checkIfAppFirstTimeInstalled()){
                        Utils.INSTANCE.checkIfAppUpdated();
                    }

                    sleep(2000);
                }catch(InterruptedException e){
                    e.printStackTrace();
                }finally{
                    Intent i;
                    if(!SettingsManager.getInstance().isFirstUse()) {
                        i = new Intent(SplashScreen.this, Home.class);
                    } else {
                        i = new Intent(SplashScreen.this, IntroActivity.class);
                    }
                    startActivity(i);
                }
            }
        };
        timerThread.start();
    }

    private void createUUIDIfNecessary(){
        if(SettingsManager.getInstance().getUUID().equals("")) {
            SettingsManager.getInstance().setUUID(UUID.randomUUID().toString().toUpperCase());
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        finish();
    }
}