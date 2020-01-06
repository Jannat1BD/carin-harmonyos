package com.lifesensegroup.carin.manager

import android.app.Activity
import android.bluetooth.*
import android.content.Context
import android.os.Handler
import android.util.Log
import com.lifesensegroup.carin.enumeration.SensorCommand
import com.lifesensegroup.carin.interfaces.SensorBlinkerDelegate
import com.lifesensegroup.carin.interfaces.SensorDiscovererDelegate
import com.lifesensegroup.carin.model.App
import com.lifesensegroup.carin.util.BluetoothUtils
import com.lifesensegroup.carin.util.loop
import org.jetbrains.anko.doAsync
import org.jetbrains.anko.uiThread

class SensorBlinkingManager private constructor(private val delegate: SensorBlinkerDelegate) {

    private val NUMBER_OF_BLINKS = 3
    private val BLINKING_INTERVAL: Long = 1000

    companion object {
        @Volatile
        private var instance: SensorBlinkingManager? = null

        fun getInstance(delegate: SensorBlinkerDelegate): SensorBlinkingManager =
                instance ?: synchronized(this) {
                    instance ?: SensorBlinkingManager(delegate).also { instance = it }
                }
    }

    private val activity = delegate as? Activity
    private var gatt: BluetoothGatt? = null
    private var service: BluetoothGattService? = null
    private var char: BluetoothGattCharacteristic? = null
    private val handler = Handler()
    private var ledOn = false
    private var shouldStopBlinking = false

    private var connected = false
    private val connectionTimeHandler = Handler()
    private val CONNECTION_TIMEOUT: Long = 40000

    private val bluetoothAdapter: BluetoothAdapter? by lazy(LazyThreadSafetyMode.NONE) {
        val bluetoothManager = App.context().getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothManager.adapter
    }

    fun blink(sensor: BluetoothDevice) {
        connected = false
        connectionTimeHandler.postDelayed({
            if (!connected) {
                abortBlinking()
                delegate.connectionFailed()
            }
        }, CONNECTION_TIMEOUT)
        (delegate as? SensorDiscovererDelegate)?.let {
            SensorDiscoveryManager.getInstance(it).stopDiscovery()
        }
        delegate.connectingToSensor()
        connectTo(sensor)
    }

    private fun connectTo(sensor: BluetoothDevice) {
        sensor.connectGatt(activity, false, callback)
    }

    private val callback = object : BluetoothGattCallback() {

        override fun onConnectionStateChange(gatt: BluetoothGatt?, status: Int, newState: Int) {
            when (newState) {
                BluetoothProfile.STATE_CONNECTING -> Log.d("BT_BLINK_GATT", "Connecting")
                BluetoothProfile.STATE_CONNECTED -> {
                    Log.d("BT_BLINK_GATT", "Connected")
                    connected = true
                    gatt?.discoverServices()
                }
                BluetoothProfile.STATE_DISCONNECTED -> Log.d("BT_BLINK_GATT", "Disconnected")
            }
        }

        override fun onServicesDiscovered(bluetoothGatt: BluetoothGatt?, status: Int) {
            gatt = bluetoothGatt
            bluetoothGatt?.let { gatt ->
                if (status == BluetoothGatt.GATT_SUCCESS) {
                    gatt.getService(BluetoothUtils.serviceUUID)?.let { btService ->
                        service = btService
                        btService.getCharacteristic(BluetoothUtils.charUUID)?.let { characteristic ->
                            char = characteristic
                            doAsync {
                                Thread.sleep(500)
                                uiThread {
                                    delegate.blinkingStarted()
                                    alternateBlink()
                                }
                            }
                        }
                    }
                }
            }
        }

        override fun onCharacteristicWrite(gatt: BluetoothGatt?, characteristic: BluetoothGattCharacteristic?, status: Int) {
            characteristic?.let {
                Log.d("Characteristic written", it.getStringValue(0))
                if (shouldStopBlinking) {
                    shouldStopBlinking = false
                    ledOn = false
                    stopBlinking()
                }
            }
        }
    }

    private fun alternateBlink() {
        handler.loop({
            char?.let { localChar ->
                gatt?.let { localGatt ->
                    ledOn = !ledOn
                    localChar.setValue(ledCommand())
                    localGatt.writeCharacteristic(localChar)
                }
            }
        }, {
            prepareToStopBlinking()
        }, BLINKING_INTERVAL, NUMBER_OF_BLINKS * 2)
    }

    private fun ledCommand(): String = if (ledOn) SensorCommand.LED_ON.value else SensorCommand.LED_OFF.value

    private fun prepareToStopBlinking() {
        char?.let {
            handler.removeCallbacksAndMessages(null)
            shouldStopBlinking = true
            it.setValue(SensorCommand.LED_OFF.value)
            gatt?.writeCharacteristic(it)
        }
    }

    private fun stopBlinking() {
        handler.removeCallbacksAndMessages(null)
        connectionTimeHandler.removeCallbacksAndMessages(null)
        gatt?.disconnect()
        delegate.blinkingFinished()
    }

    fun abortBlinking() {
        prepareToStopBlinking()
        doAsync {
            Thread.sleep(700)
            stopBlinking()
        }
    }

    fun kill() {
        instance = null
    }
}