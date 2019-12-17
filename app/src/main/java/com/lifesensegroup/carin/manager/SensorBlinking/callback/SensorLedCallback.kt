package com.lifesensegroup.carin.manager.SensorBlinking.callback

import android.bluetooth.BluetoothDevice

interface SensorLedCallback {
    fun onLedStateChanged(sensor: BluetoothDevice, on: Boolean)
}