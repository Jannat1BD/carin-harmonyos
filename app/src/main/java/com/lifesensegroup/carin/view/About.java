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

    private static final int REQUEST_ENABLE_BT = 0;
    private static final int REQUEST_CONNECT_DEVICE_BT = 1;

    @BindView(R.id.tvAppVersion) TextView appVersion;
    @BindView(R.id.tvApacheLicense) TextView apacheLicense;
    @BindView(R.id.tvMITLicense) TextView mitLicense;
    @BindView(R.id.tvSensorMacAddress) TextView sensorMacAddress;

    private BluetoothAdapter bluetoothAdapter;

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

    @Override
    protected void onResume() {
        super.onResume();

        setSensorMacAddress();
    }

    public void setSensorMacAddress(){
        String sensorAddress = SettingsManager.getInstance().getSensorAddress();
        if(!sensorAddress.equals("")) {
            sensorMacAddress.setText(sensorAddress);
        } else {
            sensorMacAddress.setText(R.string.no_linked_sensor);
        }
    }

    public void exitTapped(View view) {
        finish();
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

    public void connectNewSensor(View view) {
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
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
                startActivityForResult(enableBT, REQUEST_ENABLE_BT);
            } else {
                Intent searchDevice = new Intent(this, ConnectNewSensor.class);
                startActivityForResult(searchDevice, REQUEST_CONNECT_DEVICE_BT);
                //launchDeviceSearch();
            }
        }
    }

    public void launchDeviceSearch(){
        Intent searchDevice = new Intent(this, ConnectNewSensor.class);
        startActivityForResult(searchDevice, REQUEST_CONNECT_DEVICE_BT);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        switch (requestCode){
            case REQUEST_ENABLE_BT:
                if(resultCode == RESULT_OK) {
                    launchDeviceSearch();
                }
                break;
            case REQUEST_CONNECT_DEVICE_BT:
                if(resultCode == RESULT_OK){
                    String name = data.getStringExtra(ConnectNewSensor.EXTRA_DEVICE_NAME);
                    String address = data.getStringExtra(ConnectNewSensor.EXTRA_DEVICE_ADDRESS);
                    Log.d("Extra tvName", name);
                    Log.d("Extra tvAddress", address);
                    // insert the code to connect to the device with the given tvAddress
                }
                break;
        }
    }
}
