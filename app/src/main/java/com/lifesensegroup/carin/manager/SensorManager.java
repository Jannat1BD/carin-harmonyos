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
import android.support.v4.content.LocalBroadcastManager;
import android.util.Log;
import android.os.Handler;

import com.lifesensegroup.carin.enumeration.ProfileInfo;
import com.lifesensegroup.carin.enumeration.SensorType;
import com.lifesensegroup.carin.interfaces.SensorActionDelegate;
import com.lifesensegroup.carin.interfaces.ShowScannedSensorsDelegate;
import com.lifesensegroup.carin.enumeration.Broadcast;
import com.lifesensegroup.carin.enumeration.SensorAction;
import com.lifesensegroup.carin.enumeration.Setting;
import com.lifesensegroup.carin.util.Utils;
import com.lifesensegroup.carin.util.SensorEvent;
import com.lifesensegroup.carin.util.SensorManagerExternals;

import com.lifesensegroup.carin.enumeration.DBEntryType;

import org.json.JSONObject;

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

    //private ArrayList<String> leakParams = new ArrayList<String>();

    private static final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor();

    private static final String TAG = "Bluetooth";

    private int sendStart = 0;
    private int sendStop  = 0;
    private long sendTimer = 0;
    private int sendClrF  = 0;

    private boolean readingOutEvent = false;

    public SensorEvent sensorEvent;

    private boolean isInTestMode = false;

    public BluetoothManager bluetoothManager;
    public BluetoothAdapter bluetoothAdapter;

    public List<BluetoothDevice> discoveredSensors = new ArrayList<>();

    public SensorActionDelegate sensorActionDelegate;
    public ShowScannedSensorsDelegate showScannedSensorsDelegate;

    public void setTestMode()
    {
        SensorManagerExternals.setTestMode();
        isInTestMode = true;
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

    private boolean isCycleFinished()
    {
        return DBManager.instance.getLastCycle().isFinished();
    }

  //  private void addDryToLastLeak(Date dryDate) {
  //      DBManager.instance.addDryToLastLeak(dryDate);
  //  }

    private Date getEndDate() {
        return DBManager.instance.getLastCycle().getEndDate();
    }

    private Date getStartDate() {
        return DBManager.instance.getLastCycle().getStartDate();
    }

 //   private Long getEventDate(String sensorDateString){
 //       return DBManager.instance.getLastCycle().getStartDate().getTime() + Utils.INSTANCE.getMillisFromDateStringHMS(sensorDateString);
 //   }

    private void createEventEntryInLocalDB(){

        if (sensorEvent == null) {
            Log.d(TAG, "createEventEntryInLocalDB: sensorEvent is NULL");                         // should not happen
            return;
        }
        boolean isDroplet = false;

        if (sensorEvent.EventType.contains("LEAK")) {

            if (sensorEvent.quantity == 10)
                isDroplet = true;

            SensorManagerExternals.addLeakToLastCycle(sensorEvent.date, isDroplet, sensorEvent.activity);

            //DBManager.instance.addLeakToLastCycle(sensorEvent.date, isDroplet, sensorEvent.activity);

            int leakType;
            if (isDroplet) {
                leakType = 1;
            } else {
                leakType = 10;
            }

            SensorManagerExternals.createDBEntry(DBEntryType.Leak, leakType, sensorEvent.date, "Activity: " + sensorEvent.activity + " - Day: " + String.valueOf(SensorManagerExternals.getLastCycleNumber()));
            // DBManager.instance.createDBEntry(DBEntryType.Leak, leakType, sensorEvent.date, "Activity: " + sensorEvent.activity + " - Day: " + String.valueOf(SettingsManager.getInstance().get(Setting.IntType.LastCycleNumber)));
        }

        if (sensorEvent.EventType.contains("DRY"))
        {
            SensorManagerExternals.addDryToLastLeak(sensorEvent.date);
        }
    }

    private int sendCommandsIfNeeded() {

        int delay = 0;

        if (sendClrF > 0)  // do not send more then 1 command at once so use else if or a better way
        {
            SendClrFlashnow();
            delay += 10;
            sendClrF = 0;
        } else if (sendTimer > 0) {
            SendTimerValuenow();
            delay += 10;
            sendTimer = 0;
        } else if (sendStart > 0) {
            SendStartCyclenow();
            delay += 10;
            sendStart = 0;
        } else if (sendStop > 0) {
            SendStopCyclenow();
            delay += 10;
            sendStop = 0;
        }

        return delay;
    }

    private boolean validateEvent()
    {
        boolean retVal = false;

        if  (sensorEvent.EventType != null)
        {
            if (sensorEvent.date != null)
            {
                retVal = true;
            }
            if (sensorEvent.EventType.contains("LEAK"))
            {
                retVal = false;
                if ((sensorEvent.activity != -1) && (sensorEvent.quantity != -1))                   // null was not possible for int types !?
                {
                    retVal = true;
                }
            }
        }

        return retVal;
    }


    private String chopOffBadCharacters(String input) {
        byte[] byteArr = input.getBytes();

        int cnt = 0;
        for (int c : byteArr) {
            if (c > 31) {
                cnt++;
            }
        }
        byte[] byteArr2 = new byte[cnt];
        System.arraycopy(byteArr, 0, byteArr2, 0, cnt);

        String str = new String(byteArr2);
        if (!str.contains("}")) {
            return str + "}";  // new timer value is to long so } is missing in {"TMR":"12344"}
        }
        return str;
    }

    public JSONObject parseJson(String input)
    {
        String str1 = input.replace("\'", "\"");
        String str2 = chopOffBadCharacters(str1);

        JSONObject obj;

         try {
             obj = new JSONObject(str2);
         }
         catch (Exception i)
         {
//            Log.d(TAG, "parseJson: Error");
            return null;
         }
         return obj;
    }

    public void processSensorInput(String input) {

        int delay = 1;

        JSONObject obj = parseJson(input);


        if (obj.has("CUR_EVT")) {
            // was busy with event
            if ((readingOutEvent) && (validateEvent())) {
                if ((sensorEvent.EventType.contains("LEAK")) || (sensorEvent.EventType.contains("DRY")))
                    createEventEntryInLocalDB();                                                    // only leak and dry events are supported for now, TODO: change
                SensorManagerExternals.increaseExpectedEvent();
            }
            // clear event
            sensorEvent = null;                                                                     // delete object
            readingOutEvent = false;

            int currentEventFromSensor = 0;
            // Eventnr < curent eventnr -> start readout event
            try {
                currentEventFromSensor = obj.getInt("CUR_EVT");
            }
            catch (Exception i )
            {
                return;
            }

            if ( SensorManagerExternals.getExpectedEvent() <= currentEventFromSensor) {
                sensorEvent = new SensorEvent();                                                    // create object
                requestExpectedEvent();
                delay = 5;
                readingOutEvent = true;
            } else {
                delay = delay + sendCommandsIfNeeded();                                             // return the delay for this command
            }

        } else {
            if (sensorEvent != null)
                sensorEvent.Add(obj.toString());
        }
        readValue(delay);

        return;
    }


    private void startReading(){
        readValue(1);
    }

    private void requestExpectedEvent(){

        int expectedEvent =  SensorManagerExternals.getExpectedEvent();

        if (!isInTestMode) {
            characteristic.setValue("{'R_EVT':" + expectedEvent + "}");
            Log.d(TAG, "Requesting event " + expectedEvent);
            bluetoothGattForCommunication.writeCharacteristic(characteristic);
        }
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

    private void SendTimerValuenow() {
        String timerString = "{'TMR':" + sendTimer + "}";
        writeValue(timerString,"send timer command");
    }

    public void SendTimerValue(long value){
       if (value == 0)
           value = 1;
       sendTimer = value;
    }

    private void SendStartCyclenow() {
        String eventStartString = "{'W_EVT':'START'}";
        writeValue(eventStartString,"send start command");
    }

    public void SendStartCycle(int cycleNr) {
        sendStart = 1; // cycle nr 0 is not valid (!?)
    }

    private void SendStopCyclenow() {
        String eventStopString = "{'W_EVT':'STOP'}";
        writeValue(eventStopString,"send stop command");
    }

    public void SendStopCycle(int cycleNr) {
        sendStop = 1;
    }

    public void clearAllOutstandingCommands() {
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
