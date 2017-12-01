package com.lifesensegroup.carin.view;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.manager.NotificationsManager;
import com.lifesensegroup.carin.manager.SettingsManager;

public class NotificationSettings extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_settings);
        overrideFonts(this, findViewById(android.R.id.content));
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
                ((TextView) v).setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/FuturaStd-Medium.otf"));
            }
        } catch (Exception e) {
        }
        ((Button)findViewById(R.id.button4)).setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/FuturaStd-Bold.otf"));
    }

    private void clearCheckBoxes(){
        findViewById(R.id.chkAllNotifs).setVisibility(View.INVISIBLE);
        findViewById(R.id.chkNoNotifs).setVisibility(View.INVISIBLE);
        findViewById(R.id.chkReminders).setVisibility(View.INVISIBLE);
    }

    public void allNotifsTapped(View view){
        ImageView checkBox = findViewById(R.id.chkAllNotifs);
        if (!(checkBox.getVisibility() == View.VISIBLE)) {
            clearCheckBoxes();
            checkBox.setVisibility(View.VISIBLE);
            SettingsManager.getInstance().setNotificationsFilter(NotificationsManager.NOTIFICATION);
        }
    }

    public void remindersTapped(View view){
        ImageView checkBox = (ImageView) findViewById(R.id.chkReminders);
        if (!(checkBox.getVisibility() == View.VISIBLE)) {
            clearCheckBoxes();
            checkBox.setVisibility(View.VISIBLE);
            SettingsManager.getInstance().setNotificationsFilter(NotificationsManager.REMINDER);
        }
    }

    public void noNotifsTapped(View view){
        ImageView checkBox = (ImageView) findViewById(R.id.chkNoNotifs);
        if (!(checkBox.getVisibility() == View.VISIBLE)) {
            clearCheckBoxes();
            checkBox.setVisibility(View.VISIBLE);
            SettingsManager.getInstance().setNotificationsFilter(NotificationsManager.NONE);
        }
    }

    public void nextTapped(View view){
        Intent i = new Intent(getBaseContext(), FirstUseNewCycle.class);
        startActivity(i);
    }
}
