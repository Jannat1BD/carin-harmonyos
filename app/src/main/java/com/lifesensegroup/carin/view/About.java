package com.lifesensegroup.carin.view;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import com.lifesensegroup.carin.BuildConfig;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.manager.SettingsManager;

import butterknife.BindView;
import butterknife.ButterKnife;

public class About extends AppCompatActivity {

    private static final int BLUETOOTH_REQUEST = 0;
    private static final int BLUETOOTH_REQUEST_ENABLED = 1;
    private static final int BLUETOOTH_REQUEST_DISCOVERABLE = 2;

    @BindView(R.id.tvAppVersion) TextView appVersion;
    @BindView(R.id.tvApacheLicense) TextView apacheLicense;
    @BindView(R.id.tvMITLicense) TextView mitLicense;
    @BindView(R.id.tvSensorMacAddress) TextView sensorMacAddress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        ButterKnife.bind(this);

        apacheLicense.setPaintFlags(apacheLicense.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        mitLicense.setPaintFlags(mitLicense.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        appVersion.setText(BuildConfig.VERSION_NAME);

        String deviceName = SettingsManager.getInstance().getSensorName().toUpperCase();
        String macAddress = buildMacAddress(deviceName);

        sensorMacAddress.setText(macAddress);

        overrideFonts(this, findViewById(R.id.tvAboutTitle));
    }

    public void exitTapped(View view) {
        finish();
    }

    @Override
    protected void onStart() {
        super.onStart();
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
                ((TextView) v).setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/FuturaStd-Bold.otf"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String buildMacAddress(String deviceName){
        StringBuilder sbMacAddress = new StringBuilder(deviceName.replace("LSG1 ", ""));
        int i = 2;
        while(i<deviceName.length()){
            sbMacAddress.insert(i, ":");
            i+=3;
        }
        return sbMacAddress.toString();
    }

    public void searchSensor(View view) {
        Log.d("Search device", "Pressed");
        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if(bluetoothAdapter == null){
            new AlertDialog.Builder(this)
                    .setTitle("Not compatible")
                    .setMessage("Your phone does not support Bluetooth")
                    .setPositiveButton("Exit", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface dialog, int which) {
                            System.exit(0);
                        }
                    })
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .show();
        } else {
            if(!bluetoothAdapter.isEnabled()){
                Intent enableBT = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                startActivityForResult(enableBT, BLUETOOTH_REQUEST);
            } else {

            }
        }
    }
}
