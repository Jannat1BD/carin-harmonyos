package com.lsg.carin.view;

import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.lsg.carin.BuildConfig;

import com.lsg.carin.R;
import com.lsg.carin.manager.SensorManager;

import butterknife.BindView;
import butterknife.ButterKnife;

public class About extends AppCompatActivity {

    @BindView(R.id.tvAppVersion) TextView appVersion;
    @BindView(R.id.tvApacheLicense) TextView apacheLicense;
    @BindView(R.id.tvMITLicense) TextView mitLicense;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        ButterKnife.bind(this);

        apacheLicense.setPaintFlags(apacheLicense.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        mitLicense.setPaintFlags(mitLicense.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        appVersion.setText(BuildConfig.VERSION_NAME);

        overrideFonts(this, findViewById(R.id.tvAboutTitle));
    }

    public void exitTapped(View view) {
        finish();
    }

    @Override
    protected void onStart() {
        super.onStart();
        SensorManager.getInstance().setDelegate(this);
    }

    public void settingsTapped(View view) {
        Intent i = new Intent(getBaseContext(), Settings.class);
        startActivity(i);
    }

    public void apacheLicenseClicked(View view){
        Intent i = new Intent(About.this, ApacheLicense.class);
        startActivity(i);
    }

    public void mitLicenseClicked(View view){
        Intent i = new Intent(About.this, MITLicense.class);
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
                ((TextView) v).setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/Futura Bold BT.ttf"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
