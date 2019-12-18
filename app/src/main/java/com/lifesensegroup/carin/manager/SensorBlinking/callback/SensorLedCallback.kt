package com.lifesensegroup.carin.manager.SensorBlinking.callback

import android.bluetooth.BluetoothDevice

interface SensorLedCallback {
    /**
     * Called when the data has been sent to the connected device.
     *
     * @param sensor the target device.
     * @param on true when LED was enabled, false when disabled.
     */
    fun onLedStateChanged(sensor: BluetoothDevice, on: Boolean)
}