package com.lifesensegroup.carin.view;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.support.annotation.NonNull;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.AppCompatButton;
import android.support.v7.widget.AppCompatImageButton;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.adapter.SensorsRecyclerViewAdapter;
import com.lifesensegroup.carin.enumeration.ProfileInfo;
import com.lifesensegroup.carin.enumeration.SensorType;
import com.lifesensegroup.carin.interfaces.SensorActionDelegate;
import com.lifesensegroup.carin.interfaces.ShowScannedSensorsDelegate;
import com.lifesensegroup.carin.manager.ProfileManager;
import com.lifesensegroup.carin.manager.SensorManager;
import com.lifesensegroup.carin.manager.SettingsManager;
import com.lifesensegroup.carin.model.SensorItem;
import com.lifesensegroup.carin.enumeration.SensorAction;
import com.lifesensegroup.carin.enumeration.Setting;
import com.lifesensegroup.carin.util.Utils;
import com.lifesensegroup.carin.util.ExtensionsKt;

import java.util.Date;

import butterknife.BindView;
import butterknife.ButterKnife;


public class ConnectNewSensor extends AppCompatActivity implements SensorActionDelegate, ShowScannedSensorsDelegate {

    /**
     * Return Intent extra
     */
    public static String EXTRA_DEVICE_NAME = "device_name";
    public static String EXTRA_DEVICE_ADDRESS = "device_address";

    private SensorsRecyclerViewAdapter sensorsRecyclerViewAdapter;

    private static final int REQUEST_ENABLE_BT = 1;

    private Boolean COMING_FROM_INTRO;

    @BindView(R.id.rvSensorsList) RecyclerView sensorsRecyclerView;
    //@BindView(R.id.tvNoSensorFound) TextView tvNoSensorFound;
    //@BindView(R.id.btnRefresh) AppCompatImageButton btnRefresh;
    @BindView(R.id.btnClose) AppCompatButton btnClose;
    @BindView(R.id.scanningProgressCircle) ProgressBar scanningProgressBar;
    @BindView(R.id.btnInfo) AppCompatImageButton btnInfo;
    @BindView(R.id.btnConnect) AppCompatButton btnConnect;

    private boolean discoveryFinished = false;
    private boolean infoGuideDisplayed = false;

    private SensorActionPopup sensorActionPopup;
    private final int POPUP_REQUEST_CODE = 1;

    private SensorManager sensorManager;
    private BluetoothAdapter bluetoothAdapter;

    private Date startSavingTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Setup the window
        requestWindowFeature(Window.FEATURE_INDETERMINATE_PROGRESS);
        setContentView(R.layout.activity_connect_new_sensor);

        ButterKnife.bind(this);

        COMING_FROM_INTRO = getIntent().getBooleanExtra("COMING_FROM_INTRO", false);

        if(COMING_FROM_INTRO) {
            setFirstTimeUseProperties();
        } else {
            setLaterTimeUseProperties();
        }

        btnInfo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showConnectionGuide();
            }
        });

        sensorsRecyclerViewAdapter = new SensorsRecyclerViewAdapter(this);

        sensorManager = SensorManager.getInstance().init(this);
        bluetoothAdapter = sensorManager.bluetoothAdapter;

        checkBluetoothConnection();

        sensorsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        sensorsRecyclerView.setAdapter(sensorsRecyclerViewAdapter);
        scanningProgressBar.setVisibility(View.VISIBLE);

        sensorManager.showScannedSensorsDelegate = this;
        sensorManager.sensorActionDelegate = this;

        btnConnect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveNewSensorInfo();
            }
        });

        if(sensorManager.showScannedSensorsDelegate == null){
            sensorManager.showScannedSensorsDelegate = this;
        }

        if(Build.VERSION.SDK_INT >= 23) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                Utils.INSTANCE.askForAccessCoarseLocationPermission(this);
            } else {
                startScanning();
            }
        } else {
            startScanning();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if(requestCode == Utils.REQUEST_COARSE_LOCATION_PERMISSIONS){
            if(!(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED)){
                if(COMING_FROM_INTRO){
                    goToHome();
                } else {
                    finish();
                }
            } else {
                startScanning();
            }
        }
    }

    private void startScanning(){
        sensorsRecyclerViewAdapter.clearList();
        sensorManager.discoveredSensors.clear();
        sensorManager.scanForSensors();
    }


    private void checkBluetoothConnection(){
        if(bluetoothAdapter != null){
            if(!bluetoothAdapter.isEnabled()){
                Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                this.startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT);
            }
        } else {
            Toast.makeText(this, R.string.bluetooth_not_supported, Toast.LENGTH_SHORT).show();
        }
    }

    private void setFirstTimeUseProperties(){
        btnClose.setText(R.string.later);
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToHome();
            }
        });
    }

    private void setLaterTimeUseProperties(){
        btnClose.setText(R.string.close);
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void saveNewSensorInfo(){
        startSavingTime = new Date();
        sensorManager.setSensorAction(SensorAction.SAVE);

        showActionPopup();

        for (SensorItem sensor : sensorsRecyclerViewAdapter.getSensorsList()){
            if (sensor.isSelected()){
                SettingsManager.getInstance().set(Setting.StringType.SensorName, sensor.getName());
                SettingsManager.getInstance().set(Setting.StringType.SensorAddress, sensor.getMacAddress());
                break;
            }
        }

        shouldFinishActionInAtLeast(2000);
    }

    private void shouldFinishActionInAtLeast(long minimumTimeIntervalInMillis){
        Date now = new Date();
        long elapsedTime = now.getTime()-startSavingTime.getTime();
        if(minimumTimeIntervalInMillis<elapsedTime){
            closeActionPopup();
        } else {
            Handler handler = new Handler();
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    closeActionPopup();
                }
            }, minimumTimeIntervalInMillis-elapsedTime);
        }
    }

    private void goToHome(){
        Intent i = new Intent(ConnectNewSensor.this, Home.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        finish();
        startActivity(i);
    }

    private void deinit(){
        if (bluetoothAdapter != null) {
            bluetoothAdapter.cancelDiscovery();
        }

        sensorManager.unregisterReceiver();
        sensorManager.sensorActionDelegate = null;
        sensorManager.showScannedSensorsDelegate = null;
    }

    public void showConnectionGuide() {
        String message;
        if (ProfileManager.getInstance().get(ProfileInfo.StringType.SensorType).equals(SensorType.V2_0.name())){
            message = getResources().getString(R.string.sensor_connection_guide_sensor_v2_0);
        } else {
            message = getResources().getString(R.string.sensor_connection_guide_sensor_v2_1);
        }

        AlertDialog alert = new AlertDialog.Builder(this)
                .setMessage(message)
                .setPositiveButton(R.string.got_it, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                    }
                }).show();
        ExtensionsKt.customized(alert);
    }

    public void enableConnectButton(){
        btnConnect.setEnabled(true);
        btnConnect.setAlpha(1);
    }

    @Override
    public void actionStarted() {
        showActionPopup();
    }

    @Override
    public void actionFinished() {
        closeActionPopup();
    }

    @Override
    public void newSensorDiscovered(BluetoothDevice sensor) {
        sensorsRecyclerViewAdapter.addSensor(new SensorItem(sensor.getName(), sensor.getAddress()));
        if(scanningProgressBar.getVisibility() == View.VISIBLE){
            scanningProgressBar.setVisibility(View.GONE);
        }
    }

    private void showActionPopup(){
        SensorAction sensorAction = sensorManager.getSensorAction();
        if (sensorAction != null) {
            sensorActionPopup = new SensorActionPopup();
            Intent i = new Intent(ConnectNewSensor.this, sensorActionPopup.getClass());
            switch (sensorAction){
                case BLINK:
                    i.putExtra("actionName", getResources().getString(R.string.blinking));
                    break;
                case SAVE:
                    i.putExtra("actionName", getResources().getString(R.string.connecting));
                    break;
                default:
                    Log.e("Sensor action", "Wrong value");
                    return;
            }
            startActivityForResult(i, POPUP_REQUEST_CODE);
        }
    }

    private void closeActionPopup(){
        if(sensorActionPopup != null) {
            finishActivity(POPUP_REQUEST_CODE);
            if(sensorManager.getSensorAction() == SensorAction.SAVE) {
                if (COMING_FROM_INTRO) {
                    Intent i = new Intent(this, Home.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(i);
                }
                finish();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        deinit();
    }
}
