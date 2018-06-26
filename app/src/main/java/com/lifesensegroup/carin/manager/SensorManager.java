package com.lifesensegroup.carin.manager;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.support.v4.content.LocalBroadcastManager;
import android.util.Log;
import android.os.Handler;

import com.lifesensegroup.carin.interfaces.SensorActionDelegate;
import com.lifesensegroup.carin.interfaces.ShowScannedSensorsDelegate;
import com.lifesensegroup.carin.util.Broadcast;
import com.lifesensegroup.carin.util.SensorAction;
import com.lifesensegroup.carin.util.Utils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Created by Francesco on 05/03/2018.
 */

public class SensorManager {

    private static SensorManager ourInstance = new SensorManager();
    public static SensorManager getInstance() {
        return ourInstance;
    }

    public SensorManager init(Context context){
        this.context = context;
        bluetoothManager = (BluetoothManager) context.getSystemService(Context.BLUETOOTH_SERVICE);
        bluetoothAdapter = bluetoothManager.getAdapter();
        return ourInstance;
    }

    private static final int REQUEST_ENABLE_BT = 1;
    private Context context;
    private BluetoothGatt bluetoothGattForCommunication;
    private BluetoothGatt bluetoothGattForBlink;
    private BluetoothGattService service;
    private BluetoothGattCharacteristic characteristic;
    private static boolean connected = false;

    private BroadcastReceiver broadcastReceiver;
    private IntentFilter intentFilter;

    private static final int STATE_DISCONNECTED = 0;
    private static final int STATE_CONNECTING = 1;
    private static final int STATE_CONNECTED = 2;

    private static final UUID serviceUUID = UUID.fromString("00001523-3EDB-ECAC-9B4B-631F8A7F885E");
    private static final UUID characteristicUUID = UUID.fromString("00001525-3EDB-ECAC-9B4B-631F8A7F885E");

    //// BLINK STUFF
    private final String ledOnCommand = "{'W_SENS':1}";
    private final String ledOffCommand = "{'W_SENS':0}";
    private Boolean isLedOn = false;
    private int blinkCounter;
    private Handler blinkHandler;
    ////

    private SensorAction sensorAction;
    public boolean autoReconnect = false;

    // FRA: Ask Marc the right level to set
    private final String sensorLevelCommand = "{'W_T_D':2}";

    private ArrayList<String> leakParams = new ArrayList<String>();

    private static final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor();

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

    public BluetoothManager bluetoothManager;
    public BluetoothAdapter bluetoothAdapter;

    public List<BluetoothDevice> discoveredSensors = new ArrayList<>();

    public SensorActionDelegate sensorActionDelegate;
    public ShowScannedSensorsDelegate showScannedSensorsDelegate;

    public void scanForSensors(){
        broadcastReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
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
                            //bluetoothAdapter.startDiscovery();
                            //context.registerReceiver(broadcastReceiver, intentFilter);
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
                        if (deviceName.contains("LSG1") && deviceName.length() == 17) {

                            if(autoReconnect){
                                if(deviceName.equals(SettingsManager.getInstance().getStringFor(SettingsManager.SettingType.SensorName))){
                                    autoReconnect = false;
                                    bluetoothAdapter.cancelDiscovery();
                                    try {
                                        startCommunication(device);
                                    } catch (IOException e) {
                                        e.printStackTrace();
                                    }
                                }
                            }

                            if(showScannedSensorsDelegate != null){
                                boolean sensorIsInList = false;

                                // FRA: I check if the sensor isn't already in the list, to avoid duplicates
                                for (BluetoothDevice sensor : discoveredSensors) {
                                    if (sensor.getName().equals(deviceName)) {
                                        sensorIsInList = true;
                                    }
                                }

                                // FRA: I exclude the sensors already in the list and my current saved sensor
                                if (!sensorIsInList) {
                                    Log.d("Sensor found", deviceName);

                                    discoveredSensors.add(device);
                                    showScannedSensorsDelegate.newSensorDiscovered(device);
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

        context.registerReceiver(broadcastReceiver, intentFilter);
        if(bluetoothAdapter != null) {
            bluetoothAdapter.startDiscovery();
        }
    }

    public void blinkSensor(final Context context, BluetoothDevice sensor) {
        // FRA: I don't know if it's the right choice, but for now I cancel discovery if I blink
        bluetoothAdapter.cancelDiscovery();
        if(sensorActionDelegate != null){
            sensorActionDelegate.actionStarted();
        }
        BluetoothGattCallback callback = new BluetoothGattCallback() {

            @Override
            public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
                super.onConnectionStateChange(gatt, status, newState);

                if(newState == STATE_CONNECTED){
                    gatt.discoverServices();
                }
            }

            @Override
            public void onServicesDiscovered(BluetoothGatt gatt, int status) {
                super.onServicesDiscovered(gatt, status);

                service = gatt.getService(serviceUUID);
                characteristic = service.getCharacteristic(characteristicUUID);
                gatt.setCharacteristicNotification(characteristic, true);

                ((Activity) context).runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        blinkCounter = 0;
                        blinkHandler = new Handler();
                        blinkLed(3, 1000);
                    }
                });
            }
        };
        bluetoothGattForBlink = sensor.connectGatt(context, true, callback);
    }

    private void blinkLed(final int times, final long intervalInMillis){
        writeLedStatus();
        isLedOn = true;
        alternateLed(times, intervalInMillis);
    }

    private void alternateLed(final int times, final long interval){
        if(isLedOn){
            blinkCounter += 1;
        }
        blinkHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                writeLedStatus();
                isLedOn = !isLedOn;
                blinkHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if(blinkCounter < times){
                            alternateLed(times, interval);
                        } else {
                            if(sensorActionDelegate != null){
                                sensorActionDelegate.actionFinished();
                                bluetoothGattForBlink.disconnect();
                            }
                        }
                    }
                }, interval);
            }
        }, interval);
    }

    public BluetoothDevice getSensorWith(String sensorMacAddress){
        return bluetoothAdapter.getRemoteDevice(sensorMacAddress);
    }

    private void writeLedStatus(){
        if(isLedOn){
            characteristic.setValue(ledOffCommand);
            bluetoothGattForBlink.writeCharacteristic(characteristic);
        } else {
            characteristic.setValue(ledOnCommand);
            bluetoothGattForBlink.writeCharacteristic(characteristic);
        }
    }

    private void startCommunication(BluetoothDevice sensor) throws IOException {
        bluetoothAdapter.cancelDiscovery();
        BluetoothGattCallback callback = new BluetoothGattCallback() {

            @Override
            public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
                super.onConnectionStateChange(gatt, status, newState);

                switch (newState){
                    case STATE_CONNECTED:
                        Log.d("Gatt", "Connected");
                        gatt.discoverServices();
                        break;
                    case STATE_CONNECTING:
                        Log.d("Gatt", "Connecting");
                        break;
                    case STATE_DISCONNECTED:
                        Log.d("Gatt", "Disconnected");
                        sendConnectionStatusBroadcast(false);
                        break;
                }
            }

            @Override
            public void onServicesDiscovered(BluetoothGatt gatt, int status) {
                super.onServicesDiscovered(gatt, status);
                Log.d("Bluetooth", "Service discovered");

                service = gatt.getService(serviceUUID);
                characteristic = service.getCharacteristic(characteristicUUID);
                bluetoothGattForCommunication.setCharacteristicNotification(characteristic, true);

                sendConnectionStatusBroadcast(true);
                startReading();
            }

            @Override
            public void onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
                super.onCharacteristicRead(gatt, characteristic, status);
                String characteristicValue = characteristic.getStringValue(0);
                Log.d(TAG, "Characteristic value: " + characteristicValue);
                processSensorInput(characteristicValue);
            }
        };

        bluetoothGattForCommunication = sensor.connectGatt(context, true, callback);
    }

    private void processSensorInput(String input){
        int delay = 0;
        if(input.contains("CUR_EVT")) {
            if(SettingsManager.getInstance().getBooleanFor(SettingsManager.SettingType.IsBuildingLeak)) {
                SettingsManager.getInstance().set(SettingsManager.SettingType.IsBuildingLeak, false);
            }
            String currentEvent = input.split(":")[1];
            currentEvent = currentEvent.split("\\}")[0];
            if (PreferenceManager.getDefaultSharedPreferences(context).getInt("expectedEvent", 1) <= Integer.valueOf(currentEvent)) {
                requestExpectedEvent();
                delay = 5;
            }
        }else if(input.contains("LEAK")){
            if(!DBManager.instance.getLastCycle().isFinished()){
                SettingsManager.getInstance().set(SettingsManager.SettingType.IsBuildingLeak, true);
            }
            leakParams.clear();
        }else if(input.contains("DRY")){
            if(!DBManager.instance.getLastCycle().isFinished()){
                SettingsManager.getInstance().set(SettingsManager.SettingType.IsBuildingDry, true);
                SettingsManager.getInstance().set(SettingsManager.SettingType.IsExpectingDry, false);
            }
            leakParams.clear();
        }else if(SettingsManager.getInstance().getBooleanFor(SettingsManager.SettingType.IsBuildingDry)) {
            if(input.contains("TMR")){
                String sensorDateString = input.split("\"")[3];
                leakParams.add(sensorDateString);
                Date dryDate = new Date(DBManager.instance.getLastCycle().getStartDate().getTime() + Utils.INSTANCE.getMillisFromDateStringHMS(sensorDateString));
                DBManager.instance.addDryToLastLeak(dryDate);
                SettingsManager.getInstance().set(SettingsManager.SettingType.IsBuildingDry, false);
            }
        }else if(SettingsManager.getInstance().getBooleanFor(SettingsManager.SettingType.IsBuildingLeak)) {
            if(input.contains("TMR")){
                String sensorDateString = input.split("\"")[3];
                Date leakDate = new Date(DBManager.instance.getLastCycle().getStartDate().getTime() + Utils.INSTANCE.getMillisFromDateStringHMS(sensorDateString));
                if (leakDate.before(DBManager.instance.getLastCycle().getEndDate())){
                    leakParams.add(sensorDateString);
                } else {
                    SettingsManager.getInstance().set(SettingsManager.SettingType.IsBuildingLeak, false);
                }

                if (SettingsManager.getInstance().getBooleanFor(SettingsManager.SettingType.IsExpectingDry)){
                    if (leakDate.after(DBManager.instance.getLastCycle().getEndDate())){
                        leakParams.add(sensorDateString);
                    }
                    Date dryDate = new Date(DBManager.instance.getLastCycle().getStartDate().getTime() + Utils.INSTANCE.getMillisFromDateStringHMS(sensorDateString));
                    DBManager.instance.addDryToLastLeak(dryDate);
                    SettingsManager.getInstance().set(SettingsManager.SettingType.IsBuildingDry, false);
                    SettingsManager.getInstance().set(SettingsManager.SettingType.IsExpectingDry, false);
                }
            }
            if(input.contains("QTY")){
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
            }
            if(input.contains("ACT")){
                String activityString = input.split("\"")[3];
                leakParams.add(activityString);
                boolean isDroplet;
                switch(leakParams.get(1)) {
                    case "true":
                        isDroplet = true;
                        break;
                    case "false":
                        isDroplet = false;
                        break;
                    default:
                        isDroplet = true;
                        break;
                }

                int activity = Integer.valueOf(leakParams.get(2));

                Date leakDate = new Date(DBManager.instance.getLastCycle().getStartDate().getTime() + Utils.INSTANCE.getMillisFromDateStringHMS(leakParams.get(0)));
                DBManager.instance.addLeakToLastCycle(leakDate, isDroplet, activity);
                
                int leakType;
                if(isDroplet){
                    leakType = 1;
                }else{
                    leakType = 10;
                }

                DBManager.instance.createDBEntry("leak", leakType, leakDate, "Activity: " + activity + " - Day: " + SettingsManager.getInstance().getIntFor(SettingsManager.SettingType.LastCycleNumber));

                SettingsManager.getInstance().set(SettingsManager.SettingType.IsBuildingLeak, false);
                SettingsManager.getInstance().set(SettingsManager.SettingType.IsExpectingDry, true);
            }
        }
        readValue(delay);
    }

    private void startReading(){
        // FRA: Enabled when ready, ask Marc
        //writeValue(sensorLevelCommand, "SensorLevelWritten");
        readValue(1);
    }

    private void requestExpectedEvent(){
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        int expectedEvent = prefs.getInt("expectedEvent", 1);
        characteristic.setValue("{'R_EVT':" + expectedEvent + "}");
        Log.d(TAG, "Requesting event " + expectedEvent);
        bluetoothGattForCommunication.writeCharacteristic(characteristic);
        expectedEvent ++;
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("expectedEvent", expectedEvent);
        editor.apply();
    }

    private void readValue(int seconds){
        Runnable task = new Runnable(){
            public void run() {
                bluetoothGattForCommunication.readCharacteristic(characteristic);
            }
        };
        worker.schedule(task, seconds, TimeUnit.SECONDS);
    }

    private void writeValue(final String value, String info){
        characteristic.setValue(value);
        if (bluetoothGattForCommunication.writeCharacteristic(characteristic)) {
            Log.i(info, "OK");
        } else {
            Log.i(info, "FAILED");
        }
    }

    private void connectToMySensor(){
        retrievePairedSensor();
    }

    private void retrievePairedSensor() {
        boolean found = false;
        Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
        for(BluetoothDevice device : pairedDevices){
            if(device.getName() != null){
                if(device.getName().equals(SettingsManager.getInstance().getStringFor(SettingsManager.SettingType.SensorName))){
                    found = true;
                    try {
                        startCommunication(device);
                    } catch (IOException e){
                        e.printStackTrace();
                    }
                    break;
                }
            }
        }
        if(!found){
            retrieveConnectedSensor();
        }
    }

    private void retrieveConnectedSensor(){
        boolean found = false;
        List<BluetoothDevice> connectedDevices = bluetoothManager.getConnectedDevices(BluetoothProfile.GATT);
        for(BluetoothDevice device : connectedDevices){
           if(device.getName() != null){
               if(device.getName().equals(SettingsManager.getInstance().getStringFor(SettingsManager.SettingType.SensorName))){
                   found = true;
                   try {
                       startCommunication(device);
                   } catch (IOException e) {
                       e.printStackTrace();
                   }
                   break;
               }
           }
        }
        if(!found){
            autoReconnect = true;
            scanForSensors();
        }
    }

    public void setSensorCommunication(Context context){
        if(!SettingsManager.getInstance().getStringFor(SettingsManager.SettingType.SensorName).equals("")){
            // FRA: If I'm in a measuring day, I connect to my sensor
            if(CycleManager.instance.isMeasuring()){
                if(!isConnected()){
                    sensorAction = SensorAction.READ;
                    connectToMySensor();
                }
            } else {
                // FRA: If I'm not in a measuring day, I interrupt the communication with the sensor
                interruptCommunication();
            }
        }
    }

    public boolean isConnected() { return connected; }

    public void setSensorAction(SensorAction sensorAction){
        this.sensorAction = sensorAction;
    }

    public SensorAction getSensorAction(){
        return sensorAction;
    }

    public void unregisterReceiver(){
        if (context != null){
            try {
                context.unregisterReceiver(broadcastReceiver);
            } catch (Exception e) {
                Log.i("", "BroadcastReceiver already unregistered");
                e.printStackTrace();
            }
        }
    }

    public boolean bluetoothManagerIsInitialized(){
        if(bluetoothManager == null){
            return false;
        } else {
            return true;
        }
    }

    private void sendConnectionStatusBroadcast(boolean newStatus){
        if(connected != newStatus) {
            connected = newStatus;
            Intent i = new Intent();
            i.setAction(Broadcast.CONNECTION_STATUS_CHANGED.name());
            LocalBroadcastManager.getInstance(context).sendBroadcast(i);
        }
    }

    public void interruptCommunication(){
        if(bluetoothGattForCommunication != null) {
            bluetoothGattForCommunication.disconnect();
        }
    }
}
