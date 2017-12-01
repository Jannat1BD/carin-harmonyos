package com.lifesensegroup.carin.view;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.manager.SettingsManager;

public class Login extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        overrideFonts(this, findViewById(android.R.id.content));
    }
    public void nextTapped(View view){
        String email = ((EditText) findViewById(R.id.edtName)).getText().toString();
        String password = ((EditText) findViewById(R.id.edtEmail)).getText().toString();
        if(password != ""){
            SettingsManager.getInstance().setPassword(password);
        }
        if(email != ""){
            SettingsManager.getInstance().setEmail(email);
        }
        Intent i = new Intent(getBaseContext(), NotificationSettings.class);
        startActivity(i);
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
        ((Button)findViewById(R.id.button3)).setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/FuturaStd-Bold.otf"));
    }
}
