package com.lifesensegroup.carin.model

import android.bluetooth.BluetoothDevice

data class SensorItem(val device: BluetoothDevice) {
    var isSelected: Boolean = false
}