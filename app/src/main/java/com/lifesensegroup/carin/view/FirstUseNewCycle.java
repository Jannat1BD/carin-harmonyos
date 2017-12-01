package com.lifesensegroup.carin.view;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.manager.SettingsManager;

public class FirstUseNewCycle extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_first_use_new_cycle);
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
        ((Button)findViewById(R.id.button6)).setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/FuturaStd-Bold.otf"));
        ((TextView)findViewById(R.id.tvStartMeasure)).setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/FuturaStd-Bold.otf"));
    }

    public void nextTapped(View view){
        SettingsManager.getInstance().setFirstUse(false);
        Intent i = new Intent(getBaseContext(), Home.class);
        // FRA: When you go to the Home, this flag clears all the activities from the stack. In this way you can't go back to the starting config through the softkeys after landing to the home.
        i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(i);
    }
}
