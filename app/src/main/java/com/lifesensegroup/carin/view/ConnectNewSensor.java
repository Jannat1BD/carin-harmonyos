package com.lifesensegroup.carin.view;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Handler;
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
import com.lifesensegroup.carin.interfaces.SensorActionDelegate;
import com.lifesensegroup.carin.manager.ConnectSensorTask;
import com.lifesensegroup.carin.manager.SensorManager;
import com.lifesensegroup.carin.manager.SensorManagerNew;
import com.lifesensegroup.carin.manager.SettingsManager;
import com.lifesensegroup.carin.model.SensorItem;
import com.lifesensegroup.carin.util.SensorAction;

import java.io.IOException;

import butterknife.BindView;
import butterknife.ButterKnife;


public class ConnectNewSensor extends AppCompatActivity implements SensorActionDelegate {

    /**
     * Tag for Log
     */
    private static final String TAG = "DeviceListActivity";

    /**
     * Return Intent extra
     */
    public static String EXTRA_DEVICE_NAME = "device_name";
    public static String EXTRA_DEVICE_ADDRESS = "device_address";

    /**
     * Member fields
     */
    private BluetoothAdapter mBtAdapter;

    /**
     * Adapter
     */
    private SensorsRecyclerViewAdapter sensorsRecyclerViewAdapter;

    private static final int REQUEST_ENABLE_BT = 1;

    private Boolean COMING_FROM_INTRO;

    @BindView(R.id.sensors_list) RecyclerView sensorsRecyclerView;
    //@BindView(R.id.tvNoSensorFound) TextView tvNoSensorFound;
    //@BindView(R.id.btnRefresh) AppCompatImageButton btnRefresh;
    @BindView(R.id.btnClose) AppCompatButton btnClose;
    @BindView(R.id.scanningProgressCircle) ProgressBar scanningProgressBar;
    @BindView(R.id.btnInfo) AppCompatImageButton btnInfo;
    @BindView(R.id.btnConnect) AppCompatButton btnConnect;

    private boolean discoveryFinished = false;

    private SensorActionPopup sensorActionPopup;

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

        // Set result CANCELED in case the user backs out
        setResult(Activity.RESULT_CANCELED);

        // Register for broadcasts when a device is discovered
        IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_FOUND);
        this.registerReceiver(mReceiver, filter);

        // Register for broadcasts when discovery has finished
        filter = new IntentFilter(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);
        this.registerReceiver(mReceiver, filter);

        // Get the local Bluetooth adapter
        mBtAdapter = BluetoothAdapter.getDefaultAdapter();

        checkBluetoothConnection();

        sensorsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        sensorsRecyclerView.setAdapter(sensorsRecyclerViewAdapter);
        scanningProgressBar.setVisibility(View.VISIBLE);

        doDiscovery();
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (!SettingsManager.getInstance().hasEverConnectedSensor()){
            showConnectionGuide();
        }
    }

    private void checkBluetoothConnection(){
        if(mBtAdapter != null){
            if(!mBtAdapter.isEnabled()){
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

        btnConnect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveNewSensorInfo();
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

        btnConnect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveNewSensorInfo();
                finish();
            }
        });
    }

    private void saveNewSensorInfo(){
        SensorManagerNew.getInstance().setSensorAction(SensorAction.SAVE);
        SettingsManager.getInstance().setEverConnectedSensor(true);
        for (SensorItem sensor : sensorsRecyclerViewAdapter.getSensorsList()){
            if (sensor.isSelected()){
                SettingsManager.getInstance().setSensorName(sensor.getSensorName());
                SettingsManager.getInstance().setSensorAddress(sensor.getSensorMacAddress());
                Toast.makeText(this, sensor.getSensorMacAddress(), Toast.LENGTH_SHORT).show();
                return;
            }
        }
    }

    private void goToHome(){
        SettingsManager.getInstance().setFirstUse(false);
        Intent i = new Intent(ConnectNewSensor.this, Home.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(i);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Make sure we're not doing discovery anymore
        if (mBtAdapter != null) {
            mBtAdapter.cancelDiscovery();
        }

        // Unregister broadcast listeners
        this.unregisterReceiver(mReceiver);
    }

    /**
     * Start device discover with the BluetoothAdapter
     */
    private void doDiscovery() {
        Log.d(TAG, "doDiscovery()");

        //progressBar.setVisibility(View.VISIBLE);

        // If we're already discovering, stop it
        if (mBtAdapter.isDiscovering()) {
            undoDiscovery();
        }

        discoveryFinished = false;

        // Request discover from BluetoothAdapter
        mBtAdapter.startDiscovery();
        /*
        progressBar.setVisibility(View.VISIBLE);
        btnRefresh.setVisibility(View.INVISIBLE);
        tvNoSensorFound.setVisibility(View.GONE);
        */

        // FRA: I set a timeout after which I cancel discovery
        int discoveryTimeout = 5000;
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                discoveryFinished = true;
                undoDiscovery();
            }
        }, discoveryTimeout);
    }

    private void undoDiscovery(){
        mBtAdapter.cancelDiscovery();
        /*
        progressBar.setVisibility(View.GONE);
        btnRefresh.setVisibility(View.VISIBLE);
        */
    }

    private void showConfirmConnectAlert(final String sensorName, final String sensorAddress){
        AlertDialog.Builder alertBuilder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            alertBuilder = new AlertDialog.Builder(ConnectNewSensor.this, android.R.style.Theme_Material_Light_Dialog_Alert);
        } else {
            alertBuilder = new AlertDialog.Builder(ConnectNewSensor.this);
        }

        alertBuilder.setTitle(getResources().getString(R.string.sensor_name) + "\n" + sensorName)
                .setMessage(R.string.link_sensor_confirmation)
                .setPositiveButton(R.string.link, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        // Create the result Intent and include the MAC tvAddress
                        Intent intent = new Intent();
                        intent.putExtra(EXTRA_DEVICE_NAME, sensorName);
                        intent.putExtra(EXTRA_DEVICE_ADDRESS, sensorAddress);

                        // Set result and finish this Activity
                        setResult(Activity.RESULT_OK, intent);

                        ConnectSensorTask connectSensorTask = new ConnectSensorTask(ConnectNewSensor.this, ConnectNewSensor.this, sensorName, sensorAddress);
                        connectSensorTask.execute();

                        //SensorManager.getInstance().reLinkNew(ConnectNewSensor.this, sensorName, sensorAddress);

                        //finish();
                    }
                })
                .setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {

                    }
                })
                .show();
    }

    private void showActionsAlert(final String sensorAddress){
        AlertDialog.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            builder = new AlertDialog.Builder(ConnectNewSensor.this, R.style.AppCompatDialog);
        } else {
            builder = new AlertDialog.Builder(ConnectNewSensor.this);
        }
        builder.setTitle(getResources().getString(R.string.what_to_do))
                .setItems(R.array.sensor_actions, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switch (which){
                            case 0:
                                try{
                                    BluetoothDevice sensor = SensorManager.getInstance().getSensorWith(sensorAddress);
                                    if(sensor != null){
                                        mBtAdapter.cancelDiscovery();
                                        SensorManager.getInstance().startCommunicationForBlinking(sensor);
                                    }
                                } catch (IOException e){
                                    e.printStackTrace();
                                }
                                Toast.makeText(getBaseContext(), R.string.blinking, Toast.LENGTH_SHORT).show();
                                break;
                            case 1:
                                Toast.makeText(getBaseContext(), "Battery level: N/A", Toast.LENGTH_SHORT).show();
                                break;
                        }
                    }
                })
        .show();
    }

    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();

            // When discovery finds a device
            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                // Get the BluetoothDevice object from the Intent
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                if(device.getName() != null) {
                    if (device.getName().contains("LSG1") && device.getName().length() == 17) {
                        sensorsRecyclerViewAdapter.addSensor(new SensorItem(device.getName(), device.getAddress()));
                        Log.d(device.getName(), "Found!");
                        //tvNoSensorFound.setVisibility(View.GONE);
                        if (scanningProgressBar.getVisibility() == View.VISIBLE) {
                            scanningProgressBar.setVisibility(View.GONE);
                        }
                    }
                }
                // When discovery is finished
            } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(action)) {
                if (sensorsRecyclerViewAdapter.getItemCount() == 0 && discoveryFinished) {
                    //tvNoSensorFound.setVisibility(View.VISIBLE);
                }
            }
        }
    };

    public void refreshResults(View view) {
        sensorsRecyclerViewAdapter.clearList();
        //tvNoSensorFound.setVisibility(View.GONE);
        doDiscovery();
    }

    public void showConnectionGuide() {
        Intent i = new Intent(getBaseContext(), SensorConnectionGuidePopup.class);
        startActivity(i);
    }

    public void enableConnectButton(){
        btnConnect.setEnabled(true);
        btnConnect.setAlpha(1);
    }

    @Override
    public void actionStarted() {
        SensorAction sensorAction = SensorManagerNew.getInstance().getSensorAction();
        if (sensorAction != null) {
            sensorActionPopup = new SensorActionPopup();
            switch (sensorAction){
                case BLINK:
                    sensorActionPopup.tvActionName.setText(R.string.blinking);
                    break;
                case SAVE:
                    sensorActionPopup.tvActionName.setText(R.string.connecting);
                    break;
                default:
                    Log.e("Sensor action", "Wrong value");
                    return;
            }

            Intent i = new Intent(ConnectNewSensor.this, sensorActionPopup.getClass());
            startActivity(i);
        }
    }

    @Override
    public void actionFinished() {

    }
}
