package com.lifesensegroup.carin.manager;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.util.Log;
import android.view.View;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.interfaces.SensorActionDelegate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Created by Francesco on 05/03/2018.
 */

public class SensorManagerNew {

    private static SensorManagerNew ourInstance = new SensorManagerNew();
    private static final int REQUEST_ENABLE_BT = 1;
    private Context context;
    private BluetoothGatt bluetoothGattForSync;
    private BluetoothGatt bluetoothGattForBlink;
    private BluetoothGattCharacteristic characteristic;
    private Activity delegate;
    private static boolean connected = false;

    public static SensorManagerNew getInstance() {
        return ourInstance;
    }
    private BroadcastReceiver broadcastReceiver;
    private IntentFilter intentFilter;

    private static final int STATE_DISCONNECTED = 0;
    private static final int STATE_CONNECTING = 1;
    private static final int STATE_CONNECTED = 2;

    private static final UUID MY_UUID = UUID.fromString("00001523-3EDB-ECAC-9B4B-631F8A7F885E");

    public final static String ACTION_GATT_CONNECTED =
            "com.example.bluetooth.le.ACTION_GATT_CONNECTED";
    public final static String ACTION_GATT_DISCONNECTED =
            "com.example.bluetooth.le.ACTION_GATT_DISCONNECTED";
    public final static String ACTION_GATT_SERVICES_DISCOVERED =
            "com.example.bluetooth.le.ACTION_GATT_SERVICES_DISCOVERED";
    public final static String ACTION_BluetoothGattDATA_AVAILABLE =
            "com.example.bluetooth.le.ACTION_DATA_AVAILABLE";
    public final static String EXTRA_DATA =
            "com.example.bluetooth.le.EXTRA_DATA";

    private static final String TAG = "Bluetooth";

    private static BluetoothAdapter bluetoothAdapter;

    private List<BluetoothDevice> discoveredSensors = new ArrayList<>();

    private SensorActionDelegate sensorActionDelegate;

    public void setDelegate(Activity delegate) {
        Log.d("Bluetooth", "Delegate is " + delegate.getClass().getSimpleName());
        this.delegate = delegate;
        setConnectedIcon();
    }

    public void setConnectedIcon(){
        final View connectedIcon = delegate.findViewById(R.id.imgConnected);
        if(connected){
            delegate.runOnUiThread(new Runnable() {
                                       @Override
                                       public void run() {
                                           connectedIcon.setVisibility(View.VISIBLE);
                                       }
                                   }
            );
        }else{
            delegate.runOnUiThread(new Runnable() {
                                       @Override
                                       public void run() {
                                           connectedIcon.setVisibility(View.INVISIBLE);
                                       }
                                   }
            );
        }
    }

    private void scanForSensors(){
        broadcastReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                // When discovery finds a device
                if(BluetoothAdapter.ACTION_STATE_CHANGED.equals(action)){
                    final int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
                    switch(state) {
                        case BluetoothAdapter.STATE_OFF:
                            Log.d("Bluetooth", "OFF");
                            break;
                        case BluetoothAdapter.STATE_TURNING_OFF:
                            Log.d("Bluetooth", "TURNING OFF");
                            break;
                        case BluetoothAdapter.STATE_ON:
                            Log.d("Bluetooth", "ON");
                            bluetoothAdapter.startDiscovery();
                            context.registerReceiver(broadcastReceiver, intentFilter);
                            break;
                        case BluetoothAdapter.STATE_TURNING_ON:
                            Log.d("Bluetooth", "TURNING ON");
                            break;
                    }
                }
                if(BluetoothDevice.ACTION_FOUND.equals(action)){
                    BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                    String deviceName = device.getName();
                    if(deviceName != null) {
                        if (deviceName.contains("LSG1") && device.getName().length() == 17) {
                            Log.d("Sensor found", deviceName);
                            discoveredSensors.add(device);
                        }
                    }
                }
            }
        };
        intentFilter = new IntentFilter();
        intentFilter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
        intentFilter.addAction(BluetoothDevice.ACTION_FOUND);
    }

    public boolean isConnected() { return connected; }
}
