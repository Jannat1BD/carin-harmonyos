package com.lifesensegroup.carin.manager.SensorBlinking.callback

import android.bluetooth.BluetoothDevice
import no.nordicsemi.android.ble.callback.DataReceivedCallback
import no.nordicsemi.android.ble.callback.DataSentCallback
import no.nordicsemi.android.ble.callback.profile.ProfileDataCallback
import no.nordicsemi.android.ble.data.Data

open class SensorLedDataCallback: ProfileDataCallback, DataReceivedCallback, DataSentCallback, SensorLedCallback {
    val STATE_ON = ""
    val STATE_OFF = ""

    override fun onLedStateChanged(sensor: BluetoothDevice, on: Boolean) {

    }

    override fun onDataSent(device: BluetoothDevice, data: Data) {

    }

    override fun onDataReceived(device: BluetoothDevice, data: Data) {

    }
}