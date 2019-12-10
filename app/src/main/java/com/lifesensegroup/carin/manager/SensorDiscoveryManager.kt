package com.lifesensegroup.carin.manager

import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import android.widget.Toast
import androidx.core.app.ActivityCompat.startActivityForResult
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.RequestCode
import com.lifesensegroup.carin.model.SensorItem
import java.util.*

object SensorDiscoveryManager {

    private var startDiscoveryDate: Date? = null
    private var bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var sensorsFound = mutableSetOf<SensorItem>()

    fun startDiscovery(activity: Activity) {
        bluetoothAdapter?.let {
            if (!it.isEnabled) {
                val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                startActivityForResult(activity, enableBtIntent, RequestCode.ENABLE_BLUETOOTH.value, null)
            }
            val filter = IntentFilter(BluetoothDevice.ACTION_FOUND)
            activity.registerReceiver(receiver, filter)
            startDiscoveryDate = Date()
            bluetoothAdapter?.startDiscovery()
        } ?: Toast.makeText(activity, R.string.bluetooth_not_supported, Toast.LENGTH_SHORT).show()
    }

    fun stopDiscovery(activity: Activity) {
        activity.unregisterReceiver(receiver)
        sensorsFound.clear()
        bluetoothAdapter?.cancelDiscovery()
    }

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            Log.d("INTENT", intent.toString())
            intent.action?.let { action ->
                Log.d("ACTION", action)
                when(intent.action) {
                    BluetoothDevice.ACTION_FOUND -> {
                        val elapsedTime = (Date().time - startDiscoveryDate!!.time) / 1000
                        Log.d("Scanned for...", "$elapsedTime seconds")
                        (intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE) as? BluetoothDevice)?.let { device ->
                            device.name?.takeIf { it.startsWith("LSG1") && !sensorsFound.map { it.name }.contains(it) }?.let { deviceName ->
                                val deviceHardwareAddress = device.address
                                sensorsFound.add(SensorItem(deviceName, deviceHardwareAddress))
                                Log.d("DEVICE FOUND", "$deviceName - $deviceHardwareAddress")
                            }
                        }
                    }
                    else -> {}
                }
            }

        }
    }
}