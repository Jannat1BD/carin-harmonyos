package com.lifesensegroup.carin.manager.SensorBlinking

import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCharacteristic
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.util.Log
import com.lifesensegroup.carin.enumeration.SensorCommand
import com.lifesensegroup.carin.interfaces.SensorActionDelegate
import com.lifesensegroup.carin.manager.SensorBlinking.callback.BlinkingManagerCallbacks
import com.lifesensegroup.carin.manager.SensorBlinking.callback.SensorLedDataCallback
import com.lifesensegroup.carin.util.BluetoothUtils
import no.nordicsemi.android.ble.BleManager
import no.nordicsemi.android.ble.data.Data


class SensorBlinkingManager private constructor(delegate: SensorActionDelegate): BleManager<BlinkingManagerCallbacks>(delegate as Context) {

    private val NUMBER_OF_BLINKS = 3
    private val INTERVAL_BETWEEN_BLINKS: Long = 1000
    private var blinksCounter = 0

    companion object {
        @Volatile
        private var instance: SensorBlinkingManager? = null

        fun getInstance(delegate: SensorActionDelegate): SensorBlinkingManager {
            return instance
                    ?: synchronized(this) {
                instance
                        ?: SensorBlinkingManager(delegate).also { instance = it}
            }
        }
    }

    private var activity = delegate as? Activity
    private val handler = Handler()
    private var isLedOn = false

    private var char: BluetoothGattCharacteristic? = null
    private var mSupported = false

    fun blinkSensor(macAddress: String) {

    }

    private val sensorLedDataCallback = object: SensorLedDataCallback() {
        override fun onDataReceived(device: BluetoothDevice, data: Data) {
            super.onDataReceived(device, data)
        }

        override fun onDataSent(device: BluetoothDevice, data: Data) {
            super.onDataSent(device, data)
        }

        override fun onInvalidDataReceived(device: BluetoothDevice, data: Data) {
            super.onInvalidDataReceived(device, data)
        }
        override fun onLedStateChanged(sensor: BluetoothDevice, on: Boolean) {
            super.onLedStateChanged(sensor, on)

            Log.d("LED", on.toString())
        }
    }

    private val gattCallback = object: BleManagerGattCallback() {

        override fun initialize() {
            super.initialize()

            readCharacteristic(char).with(sensorLedDataCallback).enqueue()
        }

        override fun isRequiredServiceSupported(gatt: BluetoothGatt): Boolean {
            gatt.getService(BluetoothUtils.serviceUUID)?.let { service ->
                char = service.getCharacteristic(BluetoothUtils.charUUID)
            }
            var writeRequest = false
            char?.let {
                val properties = it.properties
                writeRequest = properties > 0
            }
            mSupported = (char != null && writeRequest)
            return mSupported
        }

        override fun onDeviceReady() {
            super.onDeviceReady()
        }

        override fun onDeviceDisconnected() {
            char = null
        }
    }

    private fun sendLedOn(on: Boolean) {
        if (isLedOn == on) {
            return
        }
        val command = if (on) SensorCommand.LED_ON else SensorCommand.LED_OFF
        writeCharacteristic(char, command.value.toByteArray())
        isLedOn = on
    }

    fun shouldStartBlinking() {
        activity?.registerReceiver(broadcastReceiver, IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED))

        handler.apply {
            val runnable = object: Runnable {
                override fun run() {
                    sendLedOn(isLedOn)
                    handler.postDelayed(this, INTERVAL_BETWEEN_BLINKS)
                }
            }
            postDelayed(runnable, INTERVAL_BETWEEN_BLINKS)
        }
    }

    fun stopBlinking() {
        activity?.unregisterReceiver(broadcastReceiver)
        instance = null
    }

    private val broadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent?.let {
                val state = it.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.STATE_OFF)
                val prevState = it.getIntExtra(BluetoothAdapter.EXTRA_PREVIOUS_STATE, BluetoothAdapter.STATE_OFF)
                when (state) {
                    BluetoothAdapter.STATE_ON -> {
                        if (prevState != BluetoothAdapter.STATE_ON && prevState == BluetoothAdapter.STATE_TURNING_ON) {
                            // TODO something
                        }
                    }
                    BluetoothAdapter.STATE_OFF -> {
                        if (prevState != BluetoothAdapter.STATE_OFF && prevState == BluetoothAdapter.STATE_TURNING_OFF) {
                            // TODO something
                        }
                    }
                }
            }
        }
    }

    override fun getGattCallback(): BleManagerGattCallback {
        return gattCallback
    }
}