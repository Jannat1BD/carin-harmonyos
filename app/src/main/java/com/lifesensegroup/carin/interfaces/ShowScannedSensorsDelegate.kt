/*
 * Created by Francesco Narese on 02/07/18 16:30
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 02/07/18 16:30
 */

package com.lifesensegroup.carin.interfaces

import android.bluetooth.BluetoothDevice

interface ShowScannedSensorsDelegate {
    fun newSensorDiscovered(sensor: BluetoothDevice)
}