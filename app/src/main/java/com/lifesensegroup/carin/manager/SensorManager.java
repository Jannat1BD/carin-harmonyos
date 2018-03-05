package com.lifesensegroup.carin.manager;

import android.app.Activity;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.lifesensegroup.carin.R;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Observable;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static java.lang.Thread.sleep;

/**
 * Created by Enric Mayas Márquez on 21/01/16.
 * Copyright (C) 2016 Zinc
 */
public class SensorManager extends Observable{
    private static SensorManager ourInstance = new SensorManager();
    private static final int REQUEST_ENABLE_BT = 1;
    private Context applicationContext;
    private BluetoothGatt bluetoothGattForSync;
    private BluetoothGatt bluetoothGattForBlink;
    private BluetoothGattCharacteristic characteristic;
    private Activity delegate;
    private static boolean connected = false;

    private ArrayList<String> leakParams = new ArrayList<String>();

    private static final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor();

    public static SensorManager getInstance() {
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

    private SensorManager() {
        //createBroadcastReceiver();
    }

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

    public void reLink(Activity activity){
        unregisterReceiver();
        SettingsManager.getInstance().setSensorName("");
        SettingsManager.getInstance().setSensorAddress("");
        startSync(activity);
    }

    public void reLinkNew(Activity activity, String sensorName, String sensorAddress){
        //////
        long startSyncTime = new Date().getTime();
        Log.d("Syncing", "STARTED");

        unregisterReceiver();
        SettingsManager.getInstance().setSensorName("");
        SettingsManager.getInstance().setSensorAddress("");
        startSyncNew(activity, sensorName, sensorAddress);

        //////
        long endSyncTime = new Date().getTime();
        Log.d("Syncing", "FINISHED");
        Log.d("Sync time", String.valueOf(endSyncTime-startSyncTime));
    }

    public void unLink(Activity activity){
        unregisterReceiver();
    }

    private void createBroadcastReceiver() {
        //ACTION_STATE_CHANGED This broadcast contains the extra fields EXTRA_STATE and EXTRA_PREVIOUS_STATE, containing the new and old Bluetooth states, respectively. Possible values for these extra fields are STATE_TURNING_ON, STATE_ON, STATE_TURNING_OFF, and STATE_OFF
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
                            connected = false;
                            setConnectedIcon();
                            setChanged();
                            notifyObservers(connected);
                            //unLink(delegate);
                            //unregisterReceiver();
                            break;
                        case BluetoothAdapter.STATE_TURNING_OFF:
                            Log.d("Bluetooth", "TURNING OFF");
                            break;
                        case BluetoothAdapter.STATE_ON:
                            Log.d("Bluetooth", "ON");
                            //createBroadcastReceiver();
                            bluetoothAdapter.startDiscovery();
//                            startSync(delegate);
                            applicationContext.registerReceiver(broadcastReceiver, intentFilter);
                            break;
                        case BluetoothAdapter.STATE_TURNING_ON:
                            Log.d("Bluetooth", "TURNING ON");
                            break;
                    }

                }
                if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                    // Get the BluetoothDevice object from the Intent
                    BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                    String deviceName = device.getName();
                    if(deviceName != null) {
                        if (deviceName.contains("LSG1") && device.getName().length() == 17) {
                            Log.d("Bluetooth", "Sensor tvName is " + deviceName);
                            String storedName = SettingsManager.getInstance().getSensorName();
                            if (!storedName.equals("")) {
                                if (storedName.equals(deviceName)) {
                                    try {
                                        startCommunication(device);
                                        SettingsManager.getInstance().setSensorEverLinked(true);
                                    } catch (IOException e) {
                                        e.printStackTrace();
                                    }
                                }
                            } else {
                                try {
                                    startCommunication(device);
                                    SettingsManager.getInstance().setSensorName(deviceName);
                                    SettingsManager.getInstance().setSensorAddress(device.getAddress());
                                    SettingsManager.getInstance().setSensorEverLinked(true);
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                    }
                }
            }
        };
        intentFilter = new IntentFilter();
        intentFilter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
        intentFilter.addAction(BluetoothDevice.ACTION_FOUND);
    }

    private void createBroadCastReceiverNew(final String sensorName, final String sensorMacAddress){
        //ACTION_STATE_CHANGED This broadcast contains the extra fields EXTRA_STATE and EXTRA_PREVIOUS_STATE, containing the new and old Bluetooth states, respectively. Possible values for these extra fields are STATE_TURNING_ON, STATE_ON, STATE_TURNING_OFF, and STATE_OFF
        broadcastReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                // When discovery finds a device
                if (BluetoothAdapter.ACTION_STATE_CHANGED.equals(action)) {
                    final int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
                    switch(state) {
                        case BluetoothAdapter.STATE_OFF:
                            Log.d("Bluetooth", "OFF");
                            connected = false;
                            setConnectedIcon();
                            setChanged();
                            notifyObservers(connected);
                            break;
                        case BluetoothAdapter.STATE_TURNING_OFF:
                            Log.d("Bluetooth", "TURNING OFF");
                            break;
                        case BluetoothAdapter.STATE_ON:
                            Log.d("Bluetooth", "ON");
                            bluetoothAdapter.startDiscovery();
                            applicationContext.registerReceiver(broadcastReceiver, intentFilter);
                            break;
                        case BluetoothAdapter.STATE_TURNING_ON:
                            Log.d("Bluetooth", "TURNING ON");
                            break;
                    }
                }
                if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                    // Get the BluetoothDevice object from the Intent
                    //BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                    BluetoothDevice device = getSensorWith(sensorMacAddress);
                    // Add the tvName and tvAddress to an array adapter to show in a ListView
                    //mArrayAdapter.add(device.getName() + "\n" + device.getAddress());
                    if(sensorName != null) {
                        Log.d("Bluetooth", "Sensor tvName is " + sensorName);
                        try {
                            startCommunication(device);
                            SettingsManager.getInstance().setSensorName(sensorName);
                            SettingsManager.getInstance().setSensorAddress(sensorMacAddress);
                            SettingsManager.getInstance().setSensorEverLinked(true);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                        /*
                        String storedName = SettingsManager.getInstance().getSensorName();
                        if (!storedName.equals("")) {
                            if(storedName.equals(sensorName)) {
                                try {
                                    startCommunication(device);
                                    SettingsManager.getInstance().setSensorName(sensorName);
                                    SettingsManager.getInstance().setSensorAddress(sensorMacAddress);
                                    SettingsManager.getInstance().setSensorEverLinked(true);
                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                            }
                        } else {
                            try {
                                startCommunication(device);
                                SettingsManager.getInstance().setSensorName(sensorName);
                                SettingsManager.getInstance().setSensorAddress(sensorMacAddress);
                                SettingsManager.getInstance().setSensorEverLinked(true);
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                        */
                    }
                }
            }
        };
        intentFilter = new IntentFilter();
        intentFilter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
        intentFilter.addAction(BluetoothDevice.ACTION_FOUND);
    }

    private void readValue(int seconds){
        Runnable task = new Runnable(){
            public void run() {
                bluetoothGattForSync.readCharacteristic(characteristic);
            }
        };
        worker.schedule(task, seconds, TimeUnit.SECONDS);
    }

    private void writeValue(final String value, String info){

        characteristic.setValue(value);
        if (bluetoothGattForSync.writeCharacteristic(characteristic)) {
            Log.i(info, "OK");
        } else {
            Log.i(info, "FAILED");
        }
    }

    private void requestExpectedEvent(){
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(applicationContext);
        int expectedEvent = prefs.getInt("expectedEvent", 1);
        characteristic.setValue("{'R_EVT':" + expectedEvent + "}");
        Log.d(TAG, "Requesting event " + expectedEvent);
        bluetoothGattForSync.writeCharacteristic(characteristic);
        expectedEvent ++;
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("expectedEvent", expectedEvent);
        editor.apply();
    }

    private void startCommunication(BluetoothDevice device) throws IOException {
        bluetoothAdapter.cancelDiscovery();
        BluetoothGattCallback callback = new BluetoothGattCallback() {
            @Override
            public void onServicesDiscovered(BluetoothGatt gatt, int status) {
                super.onServicesDiscovered(gatt, status);
                Log.d("Bluetooth", "Service discovered");
                connected = true;
                setConnectedIcon();
                setChanged();
                notifyObservers(connected);
                BluetoothGattService service = gatt.getService(MY_UUID);
                characteristic = service.getCharacteristics().get(0);
                bluetoothGattForSync.setCharacteristicNotification(characteristic, true);

                //writeValue("{'W_T_D':2}", "Sensor level update");

                readValue(1);
            }

            @Override
            public void onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
                super.onCharacteristicChanged(gatt, characteristic);
            }

            @Override
            public void onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
                super.onCharacteristicRead(gatt, characteristic, status);
                Log.d(TAG, "Characteristic value is " + characteristic.getStringValue(0));
                processSensorInput(characteristic.getStringValue(0));
            }

            @Override
            public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
                String intentAction;
                if (newState == BluetoothProfile.STATE_CONNECTED) {
                    intentAction = ACTION_GATT_CONNECTED;
                    Log.i("Bluetooth", "Connected to GATT server.");
                    Log.i("Bluetooth", "Attempting to start service discovery:" +
                            bluetoothGattForSync.discoverServices());

                } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                    intentAction = ACTION_GATT_DISCONNECTED;
                    Log.i("Bluetooth", "Disconnected from GATT server.");
                    connected = false;
                    setConnectedIcon();
                    setChanged();
                    notifyObservers(connected);
                }
            }
        };
        bluetoothGattForSync = device.connectGatt(applicationContext, true, callback);
        bluetoothGattForSync.connect();
        Log.d("Bluetooth", String.valueOf(bluetoothGattForSync.discoverServices()));
    }

    private void processSensorInput(String input) {
        int delay = 0;
        if(input.contains("CUR_EVT")) {
            if(SettingsManager.getInstance().isBuildingLeak()) {
                SettingsManager.getInstance().setBuildingLeak(false);
            }
            String currentEvent = input.split(":")[1];
            currentEvent = currentEvent.split("\\}")[0];
            if (PreferenceManager.getDefaultSharedPreferences(applicationContext).getInt("expectedEvent", 1) <= Integer.valueOf(currentEvent)) {
                requestExpectedEvent();
                delay = 5;
            }
        }else if(input.contains("LEAK")){
            if(!DBManager.getInstance().getLastCycle(applicationContext).first.isFinished()){
                SettingsManager.getInstance().setBuildingLeak(true);
            }

            leakParams.clear();
        }else if(input.contains("DRY")){
            if(!DBManager.getInstance().getLastCycle(applicationContext).first.isFinished()){
                SettingsManager.getInstance().setBuildingDry(true);
                SettingsManager.getInstance().setExpectingDry(false);
            }
            leakParams.clear();
        }else if(SettingsManager.getInstance().isBuildingDry()) {
            if(input.contains("TMR")){
                String auxDate = input.split("\"")[3];
                String[] dates = auxDate.split(":");
                for (String date : dates) {
                    leakParams.add(date);
                }
                DBManager.getInstance().addDryToLastLeak(applicationContext, leakParams);
                SettingsManager.getInstance().setBuildingDry(false);
            }
        }else if(SettingsManager.getInstance().isBuildingLeak()) {
            if(input.contains("TMR")){
                String auxDate = input.split("\"")[3];
                String[] dates = auxDate.split(":");
                if(Integer.valueOf(dates[0]) < 24*CycleManager.getInstance().getDaysPerCycle()) {
                    for (String date : dates) {
                        leakParams.add(date);
                    }
                }else {
                    //The leak event occurred after the cycle finished
                    SettingsManager.getInstance().setBuildingLeak(false);
                }
                if(SettingsManager.getInstance().isExpectingDry()){
                    if(!(Integer.valueOf(dates[0]) < 24*CycleManager.getInstance().getDaysPerCycle())) {
                        for (String date : dates) {
                            leakParams.add(date);
                        }
                    }
                    DBManager.getInstance().addDryToLastLeak(applicationContext, leakParams);
                    SettingsManager.getInstance().setBuildingDry(false);
                    SettingsManager.getInstance().setExpectingDry(false);
                }
            }if(input.contains("QTY")){
                switch(input.split("\"")[3]){
                    case "1":
                        leakParams.add("false");
                        break;
                    case "10":
                        leakParams.add("true");
                        break;
                    default:
                        break;
                }
            }if(input.contains("ACT")){
                leakParams.add(input.split("\"")[3]);
                boolean firstDrops;
                switch(leakParams.get(3)) {
                    case "true":
                        firstDrops = true;
                        break;
                    case "false":
                        firstDrops = false;
                        break;
                    default:
                        firstDrops = true;
                        break;
                }
                Calendar startDate = CycleManager.getInstance().getCurrentCycleDate(applicationContext, false);
                startDate.add(Calendar.HOUR_OF_DAY, Integer.valueOf(leakParams.get(0)));
                startDate.add(Calendar.MINUTE, Integer.valueOf(leakParams.get(1)));
                startDate.add(Calendar.SECOND, Integer.valueOf(leakParams.get(2)));
                long millis = startDate.getTimeInMillis();
                int[] time = {startDate.get(Calendar.YEAR), startDate.get(Calendar.MONTH), startDate.get(Calendar.DAY_OF_MONTH), startDate.get(Calendar.HOUR_OF_DAY), startDate.get(Calendar.MINUTE)};
                DBManager.getInstance().addLeakToLastCycle(applicationContext, time, millis, firstDrops, Integer.valueOf(leakParams.get(4)));
                Date date = new Date(startDate.getTimeInMillis());
                if(firstDrops){
                    DBManager.getInstance().createPost(1.0f, date, "leak_type", applicationContext);
                }else{
                    DBManager.getInstance().createPost(2.0f, date, "leak_type", applicationContext);
                }
                DBManager.getInstance().createPost(Float.valueOf(leakParams.get(4)), date, "leak_act", applicationContext);
                MDLManager.getInstance().dispatchPosts(applicationContext);
                SettingsManager.getInstance().setBuildingLeak(false);
                SettingsManager.getInstance().setExpectingDry(true);
            }
        }
        readValue(delay);
    }

    public void startSync(Activity activity){
        applicationContext = activity.getApplicationContext();
        android.bluetooth.BluetoothManager bluetoothManager = (android.bluetooth.BluetoothManager) applicationContext.getSystemService(Context.BLUETOOTH_SERVICE);
        bluetoothAdapter = bluetoothManager.getAdapter();
        // Ensures Bluetooth is available on the device and it is enabled.
        // If not, displays a dialog requesting user permission to enable Bluetooth.
        if(bluetoothAdapter != null) {
            if (!bluetoothAdapter.isEnabled()) {
                Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                activity.startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT);
            }
            createBroadcastReceiver();
            bluetoothAdapter.startDiscovery();
            applicationContext.registerReceiver(broadcastReceiver, intentFilter);
        } else {
            Toast.makeText(delegate, R.string.bluetooth_not_supported, Toast.LENGTH_SHORT).show();
        }
    }

    public void startSyncNew(Activity activity, String sensorName, String sensorAddress){
        applicationContext = activity.getApplicationContext();
        android.bluetooth.BluetoothManager bluetoothManager = (android.bluetooth.BluetoothManager) applicationContext.getSystemService(Context.BLUETOOTH_SERVICE);
        bluetoothAdapter = bluetoothManager.getAdapter();
        // Ensures Bluetooth is available on the device and it is enabled.
        // If not, displays a dialog requesting user permission to enable Bluetooth.
        if(bluetoothAdapter != null) {
            if (!bluetoothAdapter.isEnabled()) {
                Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                activity.startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT);
            }
            getInstance().createBroadCastReceiverNew(sensorName, sensorAddress);
            bluetoothAdapter.startDiscovery();
            applicationContext.registerReceiver(broadcastReceiver, intentFilter);
        } else {
            Toast.makeText(delegate, R.string.bluetooth_not_supported, Toast.LENGTH_SHORT).show();
        }
    }

    public void unregisterReceiver() {
        if(applicationContext != null) {
            applicationContext.unregisterReceiver(broadcastReceiver);
        }
    }

    public BluetoothDevice getSensorWith(String macAddress){
        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        if(bluetoothAdapter != null){
            if(bluetoothAdapter.isEnabled()){
                return bluetoothAdapter.getRemoteDevice(macAddress);
            }
        }
        return null;
    }

    public void startCommunicationForBlinking(BluetoothDevice sensor) throws IOException {
        //btAdapter.cancelDiscovery();
        BluetoothGattCallback callback = new BluetoothGattCallback() {
            @Override
            public void onServicesDiscovered(BluetoothGatt gatt, int status) {
                super.onServicesDiscovered(gatt, status);

                Log.d("Gatt", gatt.toString());
                BluetoothGattService gattService = gatt.getService(MY_UUID);
                characteristic = gattService.getCharacteristics().get(0);
                gatt.setCharacteristicNotification(characteristic, true);

                blinkLed();
            }

            @Override
            public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
                super.onConnectionStateChange(gatt, status, newState);

                if (newState == BluetoothProfile.STATE_CONNECTED) {
                    Log.i("Bluetooth", "Connected to GATT server.");
                    Log.i("Bluetooth", "Attempting to start service discovery:" +
                            bluetoothGattForBlink.discoverServices());

                } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                    Log.i("Bluetooth", "Disconnected from GATT server.");
                }
            }
        };

        bluetoothGattForBlink = sensor.connectGatt(applicationContext, true, callback);
        bluetoothGattForBlink.connect();
    }

    private void blinkLed() {

        final int BLINKING_TIMES = 4;

        Runnable blinkRunnable = new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < BLINKING_TIMES; i++) {

                    try {
                        characteristic.setValue("{'W_SENS':1}");
                        bluetoothGattForBlink.writeCharacteristic(characteristic);
                        Log.i("Led", "ON");
                        sleep(1000);
                        characteristic.setValue("{'W_SENS':0}");
                        bluetoothGattForBlink.writeCharacteristic(characteristic);
                        Log.i("Led", "OFF");
                        sleep(1000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
                bluetoothGattForBlink.disconnect();
            }
        };

        Thread blinkThread = new Thread(blinkRunnable);
        blinkThread.start();
    }

    // FRA: For the Observer (Settings.java) to get the connection status
    public boolean isConnected() { return connected; }
}