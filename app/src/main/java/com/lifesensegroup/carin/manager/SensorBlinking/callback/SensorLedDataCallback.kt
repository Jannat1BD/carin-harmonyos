package com.lifesensegroup.carin.manager.SensorBlinking.callback

import android.bluetooth.BluetoothDevice
import com.lifesensegroup.carin.enumeration.SensorCommand
import no.nordicsemi.android.ble.callback.DataSentCallback
import no.nordicsemi.android.ble.callback.profile.ProfileDataCallback
import no.nordicsemi.android.ble.data.Data

abstract class SensorLedDataCallback: ProfileDataCallback, DataSentCallback, SensorLedCallback() {
    private val STATE_ON = SensorCommand.LED_ON.value
    private val STATE_OFF = SensorCommand.LED_OFF.value

    override fun onDataReceived(device: BluetoothDevice, data: Data) {
        // nothing
    }

    override fun onDataSent(device: BluetoothDevice, data: Data) {
        val state = data.getStringValue(0)
        when (state) {
            STATE_ON -> onLedStateChanged(device, true)
            STATE_OFF -> onLedStateChanged(device, false)
            else -> onInvalidDataReceived(device, data)
        }
    }
}