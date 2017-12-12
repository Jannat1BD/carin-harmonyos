package com.lifesensegroup.carin.view;

import android.app.Activity;
import android.app.Dialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.manager.SensorManager;

import java.util.Date;

import butterknife.BindView;
import butterknife.ButterKnife;

public class BluetoothDevicesList extends AppCompatActivity{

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
    private DeviceCellAdapter devicesAdapter;

    @BindView(R.id.devices_list) ListView lvDevices;
    @BindView(R.id.progressBar) ProgressBar progressBar;
    @BindView(R.id.tvNoSensorFound) TextView tvNoSensorFound;

    private static BluetoothDevicesList ourInstance = new BluetoothDevicesList();
    public static BluetoothDevicesList getInstance() {
        return ourInstance;
    }

    private Date time;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Setup the window
        requestWindowFeature(Window.FEATURE_INDETERMINATE_PROGRESS);
        setContentView(R.layout.activity_bluetooth_devices_list);

        ButterKnife.bind(this);

        time = new Date();

        devicesAdapter = new DeviceCellAdapter(this);

        setWindowSize();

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


        lvDevices.setAdapter(devicesAdapter);
        lvDevices.setOnItemClickListener(deviceClickListener);
        lvDevices.setOnItemLongClickListener(deviceLongClickListener);

        doDiscovery();

    }

    private void setWindowSize(){
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);

        int width = dm.widthPixels;
        int height = dm.heightPixels;

        getWindow().setLayout((int)(width*.9), (int)(height*.8));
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

        progressBar.setVisibility(View.VISIBLE);

        // If we're already discovering, stop it
        if (mBtAdapter.isDiscovering()) {
            mBtAdapter.cancelDiscovery();
            progressBar.setVisibility(View.GONE);
        }

        // Request discover from BluetoothAdapter
        mBtAdapter.startDiscovery();

    }

    /**
     * The on-click listener for all devices in the ListViews
     */
    private AdapterView.OnItemClickListener deviceClickListener
            = new AdapterView.OnItemClickListener() {
        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

            TextView tvName = view.findViewById(R.id.tvDeviceName);
            String name = tvName.getText().toString();
            TextView tvAddress = view.findViewById(R.id.tvDeviceMacAddress);
            String address = tvAddress.getText().toString();

            showConfirmConnectAlert(name, address);
        }
    };

    private AdapterView.OnItemLongClickListener deviceLongClickListener = new AdapterView.OnItemLongClickListener() {
        @Override
        public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {

            //showActionsAlert();

            return true;
        }
    };

    private void showConfirmConnectAlert(final String sensorName, final String sensorAddress){
        AlertDialog.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            builder = new AlertDialog.Builder(this, android.R.style.Theme_Material_Light_Dialog_Alert);
        } else {
            builder = new AlertDialog.Builder(this);
        }
        builder.setTitle("Sensor name:\n" + sensorName)
                .setMessage("Are you sure you want to link this sensor?")
                .setPositiveButton(R.string.link, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        // Create the result Intent and include the MAC add
                        Intent intent = new Intent();
                        intent.putExtra(EXTRA_DEVICE_NAME, sensorName);
                        intent.putExtra(EXTRA_DEVICE_ADDRESS, sensorAddress);

                        // Set result and finish this Activity
                        setResult(Activity.RESULT_OK, intent);

                        SensorManager.getInstance().reLinkNew(BluetoothDevicesList.this, sensorName, sensorAddress);

                        finish();
                    }
                })
                .setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {

                    }
                })
                .show();
    }

    private void showActionsAlert(){
        AlertDialog.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            //builder = new AlertDialog.Builder(getApplicationContext(), android.R.style.Theme_Material_Light_Dialog_Alert);
            builder = new AlertDialog.Builder(BluetoothDevicesList.this, R.style.AppCompatDialog);
        } else {
            builder = new AlertDialog.Builder(BluetoothDevicesList.this);
        }
        builder.setTitle("What to do?")
                .setItems(R.array.sensor_actions, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switch (which){
                            case 0:
                                Toast.makeText(getBaseContext(), "Blink", Toast.LENGTH_SHORT).show();
                                break;
                            case 1:
                                Toast.makeText(getBaseContext(), "Battery", Toast.LENGTH_SHORT).show();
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
                    if (device.getName().contains("LSG1")) {
                        devicesAdapter.addDevice(new DeviceCell(device.getName(), device.getAddress()));
                        progressBar.setVisibility(View.GONE);
                        tvNoSensorFound.setVisibility(View.GONE);
                    }
                }
                // When discovery is finished
            } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(action)) {
                if (devicesAdapter.getCount() == 0) {
                    Date now = new Date();
                    progressBar.setVisibility(View.GONE);
                    // FRA: If I don't have results for at least 1 second after refresh, I show the "no sensor found" textview
                    if (now.getTime() - time.getTime() > 1000)

                        tvNoSensorFound.setVisibility(View.VISIBLE);
                }
            }
        }
    };

    public void refreshResults(View view) {
        time = new Date();
        tvNoSensorFound.setVisibility(View.GONE);
        devicesAdapter.clearList();
        doDiscovery();
    }

    public void close(View view) {
        finish();
    }
}
