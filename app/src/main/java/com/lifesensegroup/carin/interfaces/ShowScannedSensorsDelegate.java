package com.lifesensegroup.carin.interfaces;

import android.bluetooth.BluetoothDevice;

/**
 * Created by Francesco on 06/03/2018.
 */

public interface ShowScannedSensorsDelegate {
    void newSensorDiscovered(BluetoothDevice sensor);
}
