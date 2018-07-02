package com.lifesensegroup.carin.view;

import android.bluetooth.BluetoothAdapter;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Paint;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.AppCompatButton;
import android.support.v7.widget.AppCompatImageButton;
import android.support.v7.widget.AppCompatTextView;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import com.lifesensegroup.carin.BuildConfig;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.manager.SettingsManager;
import com.lifesensegroup.carin.util.SettingType;

import butterknife.BindView;
import butterknife.ButterKnife;

public class About extends AppCompatActivity {

    private static final int REQUEST_ENABLE_BT = 0;
    private static final int REQUEST_CONNECT_DEVICE_BT = 1;

    @BindView(R.id.tvAppVersion) AppCompatTextView tvAppVersion;
    @BindView(R.id.tvApacheLicense) AppCompatTextView tvApacheLicense;
    @BindView(R.id.tvMITLicense) AppCompatTextView tvMitLicense;
    @BindView(R.id.tvSensorMacAddress) AppCompatTextView tvSensorMacAddress;
    @BindView(R.id.btnClose) AppCompatImageButton btnClose;
    @BindView(R.id.btnConnectNewSensor) AppCompatButton btnConnectNewSensor;
    @BindView(R.id.tvTermsAndConditions) AppCompatTextView tvTermsAndConditions;
    @BindView(R.id.tvPrivacyPolicy) AppCompatTextView tvPrivacyPolicy;

    private BluetoothAdapter bluetoothAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        ButterKnife.bind(this);

        tvApacheLicense.setPaintFlags(tvApacheLicense.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
        tvMitLicense.setPaintFlags(tvMitLicense.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        tvAppVersion.setText(BuildConfig.VERSION_NAME);

        setButtonsListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();

        setSensorMacAddress();
    }

    private void setButtonsListeners(){
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnConnectNewSensor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                connectNewSensor();
            }
        });

        tvTermsAndConditions.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(About.this, TermsAndConditions.class));
            }
        });

        tvPrivacyPolicy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(About.this, PrivacyPolicy.class));
            }
        });

        tvApacheLicense.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(About.this, ApacheLicense.class);
                startActivity(i);
            }
        });

        tvMitLicense.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(About.this, MITLicense.class);
                startActivity(i);
            }
        });

    }

    public void setSensorMacAddress(){
        String sensorAddress = (String)SettingsManager.getInstance().get(SettingType.SensorAddress);
        if(!sensorAddress.equals("")) {
            tvSensorMacAddress.setText(sensorAddress);
        } else {
            tvSensorMacAddress.setText(R.string.None);
        }
    }

    public void connectNewSensor(){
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
