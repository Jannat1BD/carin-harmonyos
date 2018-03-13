package com.lifesensegroup.carin.manager;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.support.v4.content.LocalBroadcastManager;
import android.util.Log;
import android.view.View;
import android.os.Handler;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.interfaces.SensorActionDelegate;
import com.lifesensegroup.carin.interfaces.ShowScannedSensorsDelegate;
import com.lifesensegroup.carin.util.Broadcast;
import com.lifesensegroup.carin.util.SensorAction;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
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



public class SensorManagerNew {

    private static SensorManagerNew ourInstance = new SensorManagerNew();
    public static SensorManagerNew getInstance() {
        return ourInstance;
    }

    public SensorManagerNew init(Context context){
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
    private Activity connectionFeedbackDelegate;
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

    public void setConnectionFeedbackDelegate(Activity connectionFeedbackDelegate) {
        Log.d("Bluetooth", "Delegate is " + connectionFeedbackDelegate.getClass().getSimpleName());
        this.connectionFeedbackDelegate = connectionFeedbackDelegate;
        setConnectedIcon();
    }

    public void setConnectedIcon(){
        final View connectedIcon = connectionFeedbackDelegate.findViewById(R.id.imgConnected);
        if(connected){
            connectionFeedbackDelegate.runOnUiThread(new Runnable() {
                                       @Override
                                       public void run() {
                                           connectedIcon.setVisibility(View.VISIBLE);
                                       }
                                   }
            );
        }else{
            connectionFeedbackDelegate.runOnUiThread(new Runnable() {
                                       @Override
                                       public void run() {
                                           connectedIcon.setVisibility(View.INVISIBLE);
                                       }
                                   }
            );
        }
    }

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
                                if(deviceName.equals(SettingsManager.getInstance().getSensorName())){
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
                                if (!sensorIsInList && !SettingsManager.getInstance().getSensorName().equals(deviceName)) {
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
        bluetoothAdapter.startDiscovery();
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

                Log.d("GATT", gatt.getServices().toString());
                service = gatt.getService(serviceUUID);
                characteristic = service.getCharacteristic(characteristicUUID);
                gatt.setCharacteristicNotification(characteristic, true);

                /*
                if(sensorActionDelegate != null){
                    sensorActionDelegate.actionStarted();
                }*/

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
                        //setConnectionStatusForDelegate(false);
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
                //setConnectionStatusForDelegate(true);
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
            if(SettingsManager.getInstance().isBuildingLeak()) {
                SettingsManager.getInstance().setBuildingLeak(false);
            }
            String currentEvent = input.split(":")[1];
            currentEvent = currentEvent.split("\\}")[0];
            if (PreferenceManager.getDefaultSharedPreferences(context).getInt("expectedEvent", 1) <= Integer.valueOf(currentEvent)) {
                requestExpectedEvent();
                delay = 5;
            }
        }else if(input.contains("LEAK")){
            if(!DBManager.getInstance().getLastCycle(context).first.isFinished()){
                SettingsManager.getInstance().setBuildingLeak(true);
            }

            leakParams.clear();
        }else if(input.contains("DRY")){
            if(!DBManager.getInstance().getLastCycle(context).first.isFinished()){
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
                DBManager.getInstance().addDryToLastLeak(context, leakParams);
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
                    DBManager.getInstance().addDryToLastLeak(context, leakParams);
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
                Calendar startDate = CycleManager.getInstance().getCurrentCycleDate(context, false);
                startDate.add(Calendar.HOUR_OF_DAY, Integer.valueOf(leakParams.get(0)));
                startDate.add(Calendar.MINUTE, Integer.valueOf(leakParams.get(1)));
                startDate.add(Calendar.SECOND, Integer.valueOf(leakParams.get(2)));
                long millis = startDate.getTimeInMillis();
                int[] time = {startDate.get(Calendar.YEAR), startDate.get(Calendar.MONTH), startDate.get(Calendar.DAY_OF_MONTH), startDate.get(Calendar.HOUR_OF_DAY), startDate.get(Calendar.MINUTE)};
                DBManager.getInstance().addLeakToLastCycle(context, time, millis, firstDrops, Integer.valueOf(leakParams.get(4)));
                Date date = new Date(startDate.getTimeInMillis());
                if(firstDrops){
                    DBManager.getInstance().createPost(1.0f, date, "leak_type", context);
                }else{
                    DBManager.getInstance().createPost(2.0f, date, "leak_type", context);
                }
                DBManager.getInstance().createPost(Float.valueOf(leakParams.get(4)), date, "leak_act", context);
                MDLManager.getInstance().dispatchPosts(context);
                SettingsManager.getInstance().setBuildingLeak(false);
                SettingsManager.getInstance().setExpectingDry(true);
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
        Set<BluetoothDevice> pairedSensors = bluetoothAdapter.getBondedDevices();
        for(BluetoothDevice sensor : pairedSensors){
            if(sensor.getName() != null){
                if(sensor.getName().equals(SettingsManager.getInstance().getSensorName())){
                    try {
                        found = true;
                        startCommunication(sensor);
                    } catch (IOException e){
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

    public void shouldStartReadingFromSensor(Context context){
        if(SettingsManager.getInstance().hasEverConnectedSensor()){
            if(CycleManager.getInstance().isMeasuring(context)){
                if(!isConnected()){
                    sensorAction = SensorAction.READ;
                    connectToMySensor();
                }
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
            context.unregisterReceiver(broadcastReceiver);
        }
    }

    public boolean bluetoothManagerIsInitialized(){
        if(bluetoothManager == null){
            return false;
        } else {
            return true;
        }
    }

    private void setConnectionStatusForDelegate(boolean newState){
        if(connectionFeedbackDelegate != null){
            if(newState != connected){
                connected = newState;
                setConnectedIcon();
            }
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
}
