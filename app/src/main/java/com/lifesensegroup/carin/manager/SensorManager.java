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
import android.preference.PreferenceManager;
import android.support.v4.content.LocalBroadcastManager;
import android.util.Log;
import android.os.Handler;

import com.lifesensegroup.carin.interfaces.SensorActionDelegate;
import com.lifesensegroup.carin.interfaces.ShowScannedSensorsDelegate;
import com.lifesensegroup.carin.enumeration.Broadcast;
import com.lifesensegroup.carin.enumeration.SensorAction;
import com.lifesensegroup.carin.enumeration.Setting;
import com.lifesensegroup.carin.util.Utils;
import com.lifesensegroup.carin.enumeration.DBEntryType;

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

    private int sendStart = 0;
    private int sendStop  = 0;
    private long sendTimer = 0;
    private int sendClrF  = 0;

    private boolean readingOutEvent = false;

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
                                if(deviceName.equals(SettingsManager.getInstance().get(Setting.StringType.SensorName))){
                                    autoReconnect = false;
                                    bluetoothAdapter.cancelDiscovery();
                                    startCommunication(device);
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

    private void startCommunication(BluetoothDevice sensor) {
        bluetoothAdapter.cancelDiscovery();
        BluetoothGattCallback callback = new BluetoothGattCallback() {

            @Override
            public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
                super.onConnectionStateChange(gatt, status, newState);

                switch (newState){
                    case STATE_CONNECTED:
                        Log.d("Gatt", "Connected");
                        gatt.discoverServices();
                        long epoch = System.currentTimeMillis()/1000;
                        SendTimerValue(epoch);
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

    private boolean isBuildingLeak(){
        return SettingsManager.getInstance().get(Setting.BooleanType.IsBuildingLeak);
    }

    private boolean isBuildingDry(){
        return SettingsManager.getInstance().get(Setting.BooleanType.IsBuildingDry);
    }

    private void setBuildingLeak(boolean value){
        SettingsManager.getInstance().set(Setting.BooleanType.IsBuildingLeak, value);
    }

    private void setBuildingDry(boolean value){
        SettingsManager.getInstance().set(Setting.BooleanType.IsBuildingDry, value);
    }

    private int getExpectedEvent(){
        return PreferenceManager.getDefaultSharedPreferences(context).getInt("expectedEvent",1);
    }

    private void setExpectingDry(boolean value){
        SettingsManager.getInstance().set(Setting.BooleanType.IsExpectingDry, value);
    }

    private boolean isExpectingDry(){
        return SettingsManager.getInstance().get(Setting.BooleanType.IsExpectingDry);
    }

    private boolean isCycleFinished()
    {
        return DBManager.instance.getLastCycle().isFinished();
    }

    private void addDryToLastLeak(Date dryDate) {
        DBManager.instance.addDryToLastLeak(dryDate);
    }

    private Date getEndDate()
    {
        return DBManager.instance.getLastCycle().getEndDate();


    }

    private Date getStartDate() {
        return DBManager.instance.getLastCycle().getStartDate();
    }

    private Long getEventDate(String sensorDateString){
        return DBManager.instance.getLastCycle().getStartDate().getTime() + Utils.INSTANCE.getMillisFromDateStringHMS(sensorDateString);
    }

    private void createEventEntryInLocalDB(){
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
        Date leakDate;
        try {
            long epoch =  Long.parseLong( leakParams.get(0), 10);
            leakDate = new Date(epoch * 1000L);
        } catch (Exception e) {
            leakDate = new Date(getEventDate(leakParams.get(0)));
        }

        DBManager.instance.addLeakToLastCycle(leakDate, isDroplet, activity);

        int leakType;
        if (isDroplet) {
            leakType = 1;
        } else {
            leakType = 10;
        }

        DBManager.instance.createDBEntry(DBEntryType.Leak, leakType, leakDate, "Activity: " + activity + " - Day: " + String.valueOf(SettingsManager.getInstance().get(Setting.IntType.LastCycleNumber)));
    }

    private void processSensorInput(String input){

        int delay = 1;
        if(input.contains("CUR_EVT")) {
            if(isBuildingLeak()) {
                setBuildingLeak(false);
            }
            String currentEvent = input.split(":")[1];
            currentEvent = currentEvent.split("\\}")[0];

            if (readingOutEvent) {
                SettingsManager.getInstance().increaseExpectedEvent();
                readingOutEvent = false;
            }

            if (getExpectedEvent() <= Integer.valueOf(currentEvent)) {
                requestExpectedEvent();
                delay = 5;
                readingOutEvent = true;
            }
        }else if(input.contains("LEAK")){
            if(!isCycleFinished()){
                setBuildingLeak(true);
            }
            leakParams.clear();
        }else if(input.contains("DRY")){
            if(!isCycleFinished()){
                setExpectingDry(false);
                setBuildingDry(true);
            }
            leakParams.clear();
        }else if(isBuildingDry()) {
            if(input.contains("TMR")){
                String sensorDateString = input.split("\"")[3];

                Date dryDate;
                try {
                    long epoch = Long.parseLong(sensorDateString, 10);
                    dryDate = new Date(epoch * 1000L);
                    //String dateTimeAsString =dryDate.toString();
                } catch (Exception e) {
                    dryDate = new Date(getEventDate(sensorDateString));
                }

                leakParams.add(sensorDateString);

                addDryToLastLeak(dryDate);
                setBuildingDry(false);
            }
        }else if(isBuildingLeak()) {
            if(input.contains("TMR")){
                String sensorDateString = input.split("\"")[3];

                Date leakDate;

                try {
                    long epoch =  Long.parseLong(sensorDateString, 10);
                    if (epoch < 1535708025) // before aug 2018
                    {
                        // probably the set timer was not send to the sensor
                        // so get current time and add the second
                        //long epoch2 = System.currentTimeMillis()/1000;
                        long epoch2 = getStartDate().getTime() / 1000;
                        epoch = epoch + epoch2;
                        sensorDateString = String.valueOf(epoch);
                    }
                    leakDate = new Date(epoch * 1000L);
                } catch (Exception e) {
                    leakDate = new Date(getEventDate(sensorDateString));
                }

                if (leakDate.before(getEndDate()) && leakDate.after(getStartDate()))
                {
                    leakParams.add(sensorDateString);
                } else {
                    setBuildingLeak(false);
                }

                if (leakDate.after(getEndDate())) {
                    leakParams.add(sensorDateString);
                }
                addDryToLastLeak(leakDate);

                /*
                if (isExpectingDry()){
                    if (leakDate.after(getEndDate())){
                        leakParams.add(sensorDateString);
                    }
                    Date dryDate = leakDate;
                    addDryToLastLeak(dryDate);
                    setBuildingDry(false);
                    setExpectingDry(false);
                }
                */
            }
            if(input.contains("QTY"))
            {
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

                createEventEntryInLocalDB();

                setExpectingDry(true);
                setBuildingLeak(false);
            }
        }
        if (readingOutEvent == true) {
            // do nothing until event reading is done
        } else if (sendClrF > 0)  // do not send more then 1 command at once so use else if or a better way
        {
            SendClrFlashnow();
            delay += 4;
            sendClrF = 0;
        } else if (sendTimer > 0)
        {
            SendTimerValuenow();
            delay += 4;
            sendTimer = 0;
        } else if (sendStart > 0)
        {
            SendStartCyclenow();
            delay += 4;
            sendStart = 0;
        } else if (sendStop > 0)
        {
            SendStopCyclenow();
            delay += 4;
            sendStop = 0;
        }

        readValue(delay);
    }

    private void startReading(){
        // FRA: Enabled when ready, ask Marc
        //writeValue(sensorLevelCommand, "SensorLevelWritten");
        readValue(1);
    }

    private void requestExpectedEvent(){
        int expectedEvent = SettingsManager.getInstance().get(Setting.IntType.ExpectedEvent);
        characteristic.setValue("{'R_EVT':" + expectedEvent + "}");
        Log.d(TAG, "Requesting event " + expectedEvent);
        bluetoothGattForCommunication.writeCharacteristic(characteristic);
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

        if (isConnected()) {
            characteristic.setValue(value);
            if (bluetoothGattForCommunication.writeCharacteristic(characteristic)) {
                Log.i(info + value, "OK");
            } else {
                Log.i(info, "FAILED");
            }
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
                if(device.getName().equals(SettingsManager.getInstance().get(Setting.StringType.SensorName))){
                    found = true;
                    startCommunication(device);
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
               if(device.getName().equals(SettingsManager.getInstance().get(Setting.StringType.SensorName))){
                   found = true;
                   startCommunication(device);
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
        if(!SettingsManager.getInstance().get(Setting.StringType.SensorName).equals("")){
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

    private void SendClrFlashnow(){
        writeValue("{'CLR_FLH':1}","send clear flash command");
    }
    public void SendClrFlash(){
        sendClrF = 1;
    }

    private void SendTimerValuenow()
    {
        StringBuilder sb = new StringBuilder();
        sb.append("{'TMR':");
        sb.append(sendTimer);
        sb.append("}");
        String strI = sb.toString();
        writeValue(strI,"send timer command");
    }
    public void SendTimerValue(long value){
       if (value == 0)
           value = 1;
       sendTimer = value;
    }

    private void SendStartCyclenow()
    {
        StringBuilder sb = new StringBuilder();
        sb.append("{'W_EVT':'");
       // sb.append(sendStart);
        sb.append("START'}");
        String strI = sb.toString();
        writeValue(strI,"send start command");

    }

    public void SendStartCycle(int cycleNr)
    {
        sendStart = 1; // cycle nr 0 is not valid (!?)
    }

    private void SendStopCyclenow()
    {
        StringBuilder sb = new StringBuilder();
        sb.append("{'W_EVT':'");
       // sb.append(sendStop);
        sb.append("STOP'}");
        String strI = sb.toString();
        writeValue(strI,"send stop command");
    }

    public void SendStopCycle(int cycleNr)
    {
        sendStop = 1;
    }

    public void clearAllOutstandingCommands()
    {
        sendStart = 0;
        sendStop  = 0;
        sendTimer = 0;
        sendClrF  = 0;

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
        return (bluetoothManager != null);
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
            SendStopCycle(1);
            SendClrFlash();

            if (isConnected()) {
                Runnable task = new Runnable() {
                    public void run() {
                        bluetoothGattForCommunication.disconnect();
                    }
                };
                worker.schedule(task, 26, TimeUnit.SECONDS);
            }
        }
    }
}
