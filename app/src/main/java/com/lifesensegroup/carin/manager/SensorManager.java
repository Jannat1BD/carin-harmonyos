package com.lifesensegroup.carin.manager;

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

import androidx.appcompat.app.AlertDialog;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import android.util.Log;
import android.widget.Toast;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.enumeration.DBEntryType;
import com.lifesensegroup.carin.enumeration.SensorCommand;
import com.lifesensegroup.carin.enumeration.SensorData;
import com.lifesensegroup.carin.enumeration.Broadcast;
import com.lifesensegroup.carin.enumeration.Setting;
import com.lifesensegroup.carin.interfaces.UpdateAlert;
import com.lifesensegroup.carin.model.Appl;
import com.lifesensegroup.carin.model.Leak;
import com.lifesensegroup.carin.util.SensorEvent;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Fixed version: first-time sensor discovery works
 * and sendGoToFirmwareUpdate is public
 */
public class SensorManager {

    private static SensorManager instance = null;

    public static SensorManager getInstance() {
        if (instance == null) {
            createInstance();
        }
        return instance;
    }

    public synchronized static void createInstance() {
        if (instance == null) {
            instance = new SensorManager();
            instance.context = Appl.context();
            instance.bluetoothManager = (BluetoothManager) Appl.context().getSystemService(Context.BLUETOOTH_SERVICE);
            instance.bluetoothAdapter = instance.bluetoothManager.getAdapter();
        }
    }

    private static final int REQUEST_ENABLE_BT = 1;
    private Context context;
    private BluetoothGatt bluetoothGattForCommunication;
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

    public boolean autoReconnect = false;

    private static final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor();

    private static final String TAG = "Bluetooth";

    private int sendStart = 0;
    private int sendStop  = 0;
    private long sendTimer = 0;
    private int sendClearFlash  = 0;
    private int sendCheckFirmware = 0;
    public int sendGoToFirmwareUpdate = 0; // <-- MADE PUBLIC
    private int expectingFirmwareVersion = 0;
    private int doFirmwareUpdate = 0;

    private boolean readingOutEvent = false;

    public SensorEvent sensorEvent;

    private boolean isInTestMode = false;

    private BluetoothManager bluetoothManager;
    private BluetoothAdapter bluetoothAdapter;

    private UpdateAlert alertForSensorFirmwareUpdateProgress = null;

    private int currentEventFromSensor = 0;
    private boolean onlySyncNoMeasurering = false;

    // NEW: Helper method to check Bluetooth before operations
    private boolean checkBluetoothBeforeOperation() {
        if (bluetoothAdapter == null) {
            Log.e(TAG, "Device doesn't support Bluetooth");
            return false;
        }

        if (!bluetoothAdapter.isEnabled()) {
            Log.e(TAG, "Bluetooth is disabled");
            // Show toast on UI thread
            if (context instanceof android.app.Activity) {
                ((android.app.Activity) context).runOnUiThread(() -> {
                    Toast.makeText(context,
                            "Please enable Bluetooth first",
                            Toast.LENGTH_LONG).show();
                });
            }
            return false;
        }
        return true;
    }

    public void setTestMode() {
        SensorManagerExternals.INSTANCE.enableTestMode();
        expectingFirmwareVersion = 1;
        isInTestMode = true;
    }

    private void scanForSensors(){
        sendSyncingStatusBroadcastTxt("looking for sensors");

        broadcastReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                if(BluetoothAdapter.ACTION_STATE_CHANGED.equals(action)){
                    final int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
                    switch(state) {
                        case BluetoothAdapter.STATE_OFF: Log.d(TAG, "OFF"); break;
                        case BluetoothAdapter.STATE_TURNING_OFF: Log.d(TAG, "TURNING OFF"); break;
                        case BluetoothAdapter.STATE_ON: Log.d(TAG, "ON"); break;
                        case BluetoothAdapter.STATE_TURNING_ON: Log.d(TAG, "TURNING ON"); break;
                    }
                }
                if(BluetoothDevice.ACTION_FOUND.equals(action)){
                    BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                    String deviceName = device.getName();
                    Log.d(TAG, "Discovered device: " + deviceName + " - " + device.getAddress());

                    if(deviceName != null && deviceName.contains("LSG1")) {
                        // Connect to any new LSG1 sensor for first-time pairing
                        autoReconnect = false;
                        bluetoothAdapter.cancelDiscovery();
                        sendSyncingStatusBroadcastTxt("synchronizing_with_the_sensor");
                        startCommunication(device);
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

    private void startCommunication(BluetoothDevice sensor) {
        bluetoothAdapter.cancelDiscovery();
        BluetoothGattCallback callback = new BluetoothGattCallback() {

            @Override
            public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
                super.onConnectionStateChange(gatt, status, newState);

                switch (newState){
                    case STATE_CONNECTED:
                        Log.d(TAG, "Connected");
                        if (sensor.getName() != null && sensor.getAddress() != null) {
                            updateSensorInfoIfNeeded(sensor.getName(), sensor.getAddress());
                        }
                        gatt.discoverServices();
                        long epoch = System.currentTimeMillis()/1000;
                        sendTimerValue(epoch);
                        break;
                    case STATE_CONNECTING: Log.d(TAG, "Connecting"); break;
                    case STATE_DISCONNECTED:
                        Log.d(TAG, "Disconnected");
                        sendConnectionStatusBroadcast(false);
                        sendSyncingStatusBroadcastTxt("");
                        break;
                }
            }

            @Override
            public void onServicesDiscovered(BluetoothGatt gatt, int status) {
                super.onServicesDiscovered(gatt, status);
                Log.d(TAG, "Service discovered");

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
                SettingsManager.getInstance().set(Setting.DateType.LastTimeDidSensorSync, new Date());
                processSensorInput(characteristicValue);
            }
        };

        bluetoothGattForCommunication = sensor.connectGatt(context, true, callback);
    }

    private void saveSensorEvent(){

        if (sensorEvent == null) {
            Log.e(TAG, "createEventEntryInLocalDB: sensorEvent is NULL"); // should not happen
            return;
        }

        if (sensorEvent.getEventType() == null) {
            Log.e(TAG, "createEventEntryInLocalDB: sensorEventType is NULL"); // should not happen
            return;
        }

        //if (sensorEvent.getEventType().contains(SensorData.LEAK.name())) {
        //   Leak lastLeak = DBManager.instance.getLastLeak();
        //   if (lastLeak != null) {
        //       if (lastLeak.getEndDate() == null) {
        //         SensorManagerExternals.INSTANCE.finishLeak(lastLeak, sensorEvent.getDate(), false);
        //     }
        // }
        //  SensorManagerExternals.INSTANCE.addLeakToCycle(sensorEvent.getDate(), sensorEvent.getActivity());
        //  }

        //if (sensorEvent.getEventType().contains(SensorData.DRY.name())) {
        //   Leak lastLeak = DBManager.instance.getLastLeak();
        //   if (lastLeak != null) {
        //       if (lastLeak.getEndDate() == null) {
        //           SensorManagerExternals.INSTANCE.finishLeak(lastLeak, sensorEvent.getDate(), true);
        //        }
        //     }
        // }
    }

    private int sendCommandsIfNeeded() {

        int delay = 0;

        if (sendCheckFirmware > 0) {
            sendReadFWNow();
            delay += 10;
            sendCheckFirmware = 0;
        } else if (sendGoToFirmwareUpdate > 0) {
            sendGoToFirmwareUpdateNow();
            delay += 60;
            sendGoToFirmwareUpdate = 0;
            doFirmwareUpdate = 1;
            Runnable task = () -> doFirmwareUpdateNow();
            worker.schedule(task, 10, TimeUnit.SECONDS);
        } else if (doFirmwareUpdate > 0) {
            doFirmwareUpdate = 0;
        } else if (sendClearFlash > 0) { // do not send more then 1 command at once so use else if or a better way
            sendClearFlashNow();
            delay += 10;
            sendClearFlash = 0;
        } else if (sendTimer > 0) {
            sendTimerValueNow();
            delay += 10;
            sendTimer = 0;
        } else if (sendStart > 0) {
            sendStartCycleNow();
            delay += 10;
            sendStart = 0;
        } else if (sendStop > 0) {
            sendStopCycleNow();
            delay += 10;
            sendStop = 0;
        }

        return delay;
    }

    private boolean validateEvent() {
        boolean retVal = false;

        if  (sensorEvent.getEventType() != null) {
            if (sensorEvent.getDate() != null) {
                retVal = true;
            }
            if (sensorEvent.getEventType().contains(SensorData.LEAK.name())) {
                // null was not possible for int types !?
                retVal = (sensorEvent.getActivity() != -1) && (sensorEvent.getQuantity() != -1);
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

    private JSONObject parseJson(String input) {
        String str1 = input.replace("'", "\"");
        String str2 = chopOffBadCharacters(str1);

        JSONObject obj;

        try {
            obj = new JSONObject(str2);
        } catch (Exception i) {
//            Log.d(TAG, "parseJson: Error");
            return null;
        }
        return obj;
    }

    void processSensorInput(String input) {
        int delay = 1;

        if (!input.contains("{")) // no json format so no event
        {
            //    sendSyncingStatusBroadcastTxt("");
            if (expectingFirmwareVersion == 1) {
                expectingFirmwareVersion = 0;     // its ok to this only here because normal json communication is bypassing this if statement
                String str2 = chopOffBadCharacters(input);
                /* convert input hexadecimal text into a integer */
                int number = 0;
                for (int i = 0; i < str2.length() && ((str2.charAt(i) != '}')); i++) {
                    if ((str2.charAt(i) >= '0') && (str2.charAt(i) <= '9')) {
                        number = (number * 16) + (str2.charAt(i) - '0');
                    }
                    if ((str2.charAt(i) >= 'A') && (str2.charAt(i) <= 'F')) {
                        number = (number * 16) + (str2.charAt(i) - 'A' + 10); // A = 10 F = 16
                    }
                    if ((str2.charAt(i) >= 'a') && (str2.charAt(i) <= 'f')) {
                        number = (number * 16) + (str2.charAt(i) - 'a' + 10); // A = 10 F = 16
                    }
                }

                if ((number > 0) && (number < 20000)) {
                    SensorManagerExternals.INSTANCE.setFWVersion(number);
                    Log.d(TAG, "Sensor Version: " + number);
                }
            }
        }
        else {
            Log.d(TAG,"BLE input : " + input);
            JSONObject obj = parseJson(input);

            if (obj.has(SensorData.CUR_EVT.name())) {
                // was busy with event
                if ((readingOutEvent) && (validateEvent())) {
                    if ((sensorEvent.getEventType().contains(SensorData.LEAK.name())) || (sensorEvent.getEventType().contains(SensorData.DRY.name()))) {
                        saveSensorEvent();  // only leak and dry events are supported for now, TODO: change
                    }
                    SensorManagerExternals.INSTANCE.increaseExpectedEvent();
                    try {
                        currentEventFromSensor = obj.getInt(SensorData.CUR_EVT.name());
                    } catch (JSONException e) {
                        currentEventFromSensor = 0; // should not happen
                    }

                    if (SensorManagerExternals.INSTANCE.getExpectedEvent() > currentEventFromSensor) // we are in sync TODO: make function because is used also a few lines from here
                    {
                        //                    //  Timer timer = new Timer();
                        //                    //  timer.schedule(sendSyncingStatusBroadcast(false,0), 0,500);
//
                        //                      Intent i = new Intent();
                        //                      i.setAction(Broadcast.SYNCING_STATUS_CHANGED.name());
//
                        //                      String txt =  "sensor in sync ";
                        //                      i.putExtra("eventInfo", txt);
                        //                      LocalBroadcastManager.getInstance(context).sendBroadcast(i);
//
                        //                      Runnable task = () -> sendSyncingStatusBroadcast(false,0);  // reset the in sync message after 3 sec
                        //                     worker.schedule(task, 3, TimeUnit.SECONDS);
                        sendSyncingStatusBroadcastTxt("lasttimesynced");
                    }
                }
                // clear event
                sensorEvent = null;      // delete object
                sendSyncingStatusBroadcast(false,0);
                readingOutEvent = false;


                // Event nr < current event nr -> start readout event
                try {
                    currentEventFromSensor = obj.getInt(SensorData.CUR_EVT.name());
                    Log.d(TAG, "sensor events : " + String.valueOf(currentEventFromSensor));
                }
                catch (Exception i) {
                    return;
                }

                if (SensorManagerExternals.INSTANCE.getExpectedEvent() <= currentEventFromSensor) {
                    sensorEvent = new SensorEvent();                                                    // create object
                    requestExpectedEvent();
                    delay = 5;
                    sendSyncingStatusBroadcast(true, currentEventFromSensor);
                    readingOutEvent = true;
                } else {
                    // everything is readout, send commands if in pipeline
                    if (!onlySyncNoMeasurering)
                        sendSyncingStatusBroadcastTxt("");
                    if ((onlySyncNoMeasurering) && (currentEventFromSensor == 0))
                        sendSyncingStatusBroadcastTxt("lasttimesynced");
                    if ((onlySyncNoMeasurering) && (currentEventFromSensor > 0))
                    {
                        sendClearFlash();  // everything read out by sync so clear flash
                        onlySyncNoMeasurering = false;
                        sendSyncingStatusBroadcastTxt("lasttimesynced");
                        //   Runnable task = () -> sendSyncingStatusBroadcast(false,0);  // reset the in sync message after 3 sec
                        //   worker.schedule(task, 30, TimeUnit.SECONDS);
                    }

                    delay = delay + sendCommandsIfNeeded();                                             // return the delay for this command and exec send commands
                }

            } else {
                if (sensorEvent != null) {
                    sensorEvent.add(obj.toString());
                }
            }
        }
        readValue(delay);
    }


    private void startReading(){
        readValue(1);
    }

    private void requestExpectedEvent(){

        int expectedEvent =  SensorManagerExternals.INSTANCE.getExpectedEvent();

        if (!isInTestMode) {
            characteristic.setValue(String.format(SensorCommand.REQUEST_EVENT.getValue(), expectedEvent));
            Log.d(TAG, "Requesting event " + expectedEvent);
            bluetoothGattForCommunication.writeCharacteristic(characteristic);
        }
    }

    private void readValue(int seconds){
        Runnable task = () -> bluetoothGattForCommunication.readCharacteristic(characteristic);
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

    public void connectToMySensor(){
        // NEW: Add Bluetooth check
        if (!checkBluetoothBeforeOperation()) {
            return;
        }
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
                    sendSyncingStatusBroadcastTxt("looking for sensors");
                    break;
                }
            }
        }
        if(!found){
            autoReconnect = true;
            scanForSensors();
        }
    }

    public void setSensorCommunication(Boolean skipMeasureringCheck) {
        // NEW: Add Bluetooth check
        if (!checkBluetoothBeforeOperation()) {
            return;
        }

        if (skipMeasureringCheck)
            onlySyncNoMeasurering = true;
        else
            onlySyncNoMeasurering = false;

        if(!SettingsManager.getInstance().get(Setting.StringType.SensorName).equals("")){
            // FRA: If I'm in a measuring day, I connect to my sensor
            //   if(CycleManager.instance.isMeasuring() || skipMeasureringCheck == true){
            if(CycleManager.Companion.getInstance().isMeasuring() || skipMeasureringCheck == true){
                if(!isConnected()){
                    if (bluetoothAdapter != null) {
                        connectToMySensor();
                    }
                }
            } else {
                // FRA: If I'm not in a measuring day, I interrupt the communication with the sensor
                interruptCommunication();
            }
        }
    }

    private void sendReadFWNow(){
        writeValue(SensorCommand.READ_FIRMWARE.getValue(),"send read firmware command");
        expectingFirmwareVersion = 1;
    }
    private void sendClearFlashNow() {
        if ((SensorManagerExternals.INSTANCE.getFWVersion() == 0) || (SensorManagerExternals.INSTANCE.getFWVersion() > 20))  // if reading of FW version went wrong version == 0, cmd supported if FW > 20
        {
            writeValue(SensorCommand.CLEAR_FLASH.getValue(), "send clear flash command");
        }
    }
    public void sendClearFlash(){
        sendClearFlash = 1;
    }

    private void sendTimerValueNow() {
        if (( SensorManagerExternals.INSTANCE.getFWVersion() == 0) || (SensorManagerExternals.INSTANCE.getFWVersion() > 20))  // if reading of FW version went wrong version == 0
        {
            writeValue(String.format(SensorCommand.SEND_TIMER.getValue(), sendTimer),"send timer command");
        }
    }

    private void sendTimerValue(long value){
        if (value == 0) {
            value = 1;
        }
        sendTimer = value;
    }

    private void sendStartCycleNow() {
        if (( SensorManagerExternals.INSTANCE.getFWVersion() == 0) || (SensorManagerExternals.INSTANCE.getFWVersion() > 20))  // if reading of FW version went wrong version == 0
        {
            writeValue(SensorCommand.START_MEASURING.getValue(),"send start command");
        }
    }

    private void sendStartCycle(int cycleNr) {
        sendStart = 1; // cycle nr 0 is not valid (!?)
    }

    private void sendStopCycleNow() {
        if (( SensorManagerExternals.INSTANCE.getFWVersion() == 0) || (SensorManagerExternals.INSTANCE.getFWVersion() > 20))  // if reading of FW version went wrong version == 0
        {
            writeValue(SensorCommand.STOP_MEASURING.getValue(),"send stop command");
        }
    }

    public void sendStopCycle() {
        sendStop = 1;
    }

    private void sendGoToFirmwareUpdateNow() {
        writeValue(SensorCommand.FIRMWARE_UPDATE.getValue(), "send firmware update");
    }

    private void doFirmwareUpdateNow() {
        bluetoothGattForCommunication.disconnect();
        SensorFirmwareUpdateManager.INSTANCE.updateFW(alertForSensorFirmwareUpdateProgress);
    }

    private void clearAllOutstandingCommands() {
        currentEventFromSensor = 0;
        sendStart = 0;
        sendStop  = 0;
        sendTimer = 0;
        sendClearFlash = 0;
        sendCheckFirmware = 0;
        expectingFirmwareVersion = 0;
        sendSyncingStatusBroadcast(false,0);
        readingOutEvent = false;
        if (SensorManagerExternals.INSTANCE.getFWVersion() == 0) {
            sendCheckFirmware = 1;
        } else {
            sendCheckFirmware = 0;
        }
    }

    public boolean isConnected() { return connected; }

    private void sendConnectionStatusBroadcast(boolean newStatus){
        if(connected != newStatus) {
            connected = newStatus;
            Intent i = new Intent();
            i.setAction(Broadcast.CONNECTION_STATUS_CHANGED.name());
            LocalBroadcastManager.getInstance(context).sendBroadcast(i);
        }
    }

    private void sendSyncingStatusBroadcastTxt(String txt)
    {
        Intent i = new Intent();
        i.setAction(Broadcast.SYNCING_STATUS_CHANGED.name());
        i.putExtra("eventInfo", txt);
        LocalBroadcastManager.getInstance(context).sendBroadcast(i);
    }

    private void sendSyncingStatusBroadcast(boolean newStatus, int nrOfEvents) {
        if ((readingOutEvent != newStatus) && (nrOfEvents > 0)) {
            readingOutEvent = newStatus;
            Intent i = new Intent();
            i.setAction(Broadcast.SYNCING_STATUS_CHANGED.name());
            int currentNr = SettingsManager.getInstance().get(Setting.IntType.ExpectedEvent);
            String cur=String.valueOf(currentNr);
            String Total = String.valueOf(nrOfEvents);
            String txt =  "Processing " + cur + " / " + Total;
            i.putExtra("eventInfo", txt);
            LocalBroadcastManager.getInstance(context).sendBroadcast(i);
        }
    }

    public void interruptCommunication(){
        if(bluetoothGattForCommunication != null) {
            if (( SensorManagerExternals.INSTANCE.getFWVersion() == 0) || (SensorManagerExternals.INSTANCE.getFWVersion() > 20))  // if reading of FW version went wrong version == 0
            {
                sendStopCycle();
                sendClearFlash();
            }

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

    public void startMeasureCarinMini() {
        SettingsManager.getInstance().increaseLastCycleNumber();
        int measuringDayNumber = SettingsManager.getInstance().get(Setting.IntType.LastCycleNumber);
        //DBManager.instance.createCycle(measuringDayNumber, new Date());
        //DBManager.instance.createDBEntry(DBEntryType.MeasuringDayStarted, measuringDayNumber, new Date(), "");
        SettingsManager.getInstance().set(Setting.IntType.ExpectedEvent, 1);

        //    NotificationsManager.getInstance().scheduleMeasureDayNotifications(Appl.context());
        NotificationsManager.getInstance().scheduleDailyNotifications(Appl.context()); // can be called many times according documentation so do not worry if you call this on more places

        SettingsManager.getInstance().set(Setting.BooleanType.HasEverMeasured, true);

    }

    public void startSync() {
        // NEW: Add Bluetooth check
        if (!checkBluetoothBeforeOperation()) {
            return;
        }

        int measuringDayNumber = SettingsManager.getInstance().get(Setting.IntType.LastCycleNumber);

        SettingsManager.getInstance().set(Setting.IntType.ExpectedEvent, 1);


        SettingsManager.getInstance().set(Setting.BooleanType.HasEverMeasured, true);

        clearAllOutstandingCommands();
        setSensorCommunication(true);

        //    long epoch = new Date().getTime() / 1000;
        //    sendTimerValue(epoch);
        //    sendStartCycle(measuringDayNumber);
    }

    public void startMeasure() {
        // NEW: Add Bluetooth check
        if (!checkBluetoothBeforeOperation()) {
            return;
        }

        SettingsManager.getInstance().increaseLastCycleNumber();
        int measuringDayNumber = SettingsManager.getInstance().get(Setting.IntType.LastCycleNumber);
        // DBManager.instance.createCycle(measuringDayNumber, new Date());
        //   DBManager.instance.createDBEntry(DBEntryType.MeasuringDayStarted, measuringDayNumber, new Date(), "");
        SettingsManager.getInstance().set(Setting.IntType.ExpectedEvent, 1);

        NotificationsManager.getInstance().scheduleMeasureDayNotifications(Appl.context());
        NotificationsManager.getInstance().scheduleDailyNotifications(Appl.context());

        SettingsManager.getInstance().set(Setting.BooleanType.HasEverMeasured, true);

        clearAllOutstandingCommands();
        setSensorCommunication(false);
        long epoch = new Date().getTime() / 1000;
        sendTimerValue(epoch);
        sendStartCycle(measuringDayNumber);
    }

    public boolean isReadingOutEvent() {
        return readingOutEvent;
    }

    public void tryToUpdateSensorFirmware(UpdateAlert alertForProgressFeedback) {
        // NEW: Add Bluetooth check
        if (!checkBluetoothBeforeOperation()) {
            return;
        }

        if (bluetoothAdapter != null) {
            sendGoToFirmwareUpdate = 1;
            alertForSensorFirmwareUpdateProgress = alertForProgressFeedback;

            if (alertForProgressFeedback instanceof AlertDialog) {
                ((AlertDialog) alertForProgressFeedback).show();
            }

            if (!isConnected()) {
                connectToMySensor();
            }
        }
    }

    private void updateSensorInfoIfNeeded(String sensorName, String sensorAddress) {
        String savedSensorName = SettingsManager.getInstance().get(Setting.StringType.SensorName);
        if (!sensorName.isEmpty()) {
            // check if this lenght check can be removed
            if ((!savedSensorName.startsWith("LSG1") || savedSensorName.length() != 17) && (sensorName.startsWith("LSG1") && sensorName.length() == 17)) {
                SettingsManager.getInstance().set(Setting.StringType.SensorName, sensorName);
                SettingsManager.getInstance().set(Setting.StringType.SensorAddress, sensorAddress);
            }
        }
    }
}