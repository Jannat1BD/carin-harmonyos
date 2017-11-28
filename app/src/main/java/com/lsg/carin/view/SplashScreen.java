package com.lsg.carin.view;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.lsg.carin.R;
import com.lsg.carin.manager.SettingsManager;

public class SplashScreen extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);

        overrideFonts(this, findViewById(R.id.tvAppName));

        Thread timerThread = new Thread(){
            public void run(){
                try{
                    SettingsManager.getInstance().initPrefs(getApplicationContext());
                    sleep(3000);
                }catch(InterruptedException e){
                    e.printStackTrace();
                }finally{
                    Intent i;
                    if(!SettingsManager.getInstance().isFirstUse()) {
                        i = new Intent(SplashScreen.this, Home.class);
                    } else {
                        i = new Intent(SplashScreen.this, Intro.class);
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

    private void overrideFonts(final Context context, final View v) {
        try {
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    View child = vg.getChildAt(i);
                    overrideFonts(context, child);
                }
            } else if (v instanceof TextView) {
                ((TextView) v).setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/FuturaStd-Bold.otf"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}