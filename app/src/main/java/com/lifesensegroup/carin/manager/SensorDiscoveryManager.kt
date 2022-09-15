package com.lifesensegroup.carin.manager

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.ParcelUuid
import android.util.Log
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.interfaces.SensorDiscovererDelegate
import com.lifesensegroup.carin.model.Appl
import com.lifesensegroup.carin.util.BluetoothUtils
import com.lifesensegroup.carin.util.Utils
import no.nordicsemi.android.support.v18.scanner.BluetoothLeScannerCompat
import no.nordicsemi.android.support.v18.scanner.ScanCallback
import no.nordicsemi.android.support.v18.scanner.ScanResult
import no.nordicsemi.android.support.v18.scanner.ScanSettings
import no.nordicsemi.android.support.v18.scanner.ScanFilter

class SensorDiscoveryManager private constructor(private val delegate: SensorDiscovererDelegate) {

    private val SCAN_PERIOD: Long = 12000

    companion object {
        @Volatile
        private var instance: SensorDiscoveryManager? = null

        fun getInstance(delegate: SensorDiscovererDelegate) =
                instance ?: synchronized(this) {
                    instance ?: SensorDiscoveryManager(delegate).also { instance = it }
                }
    }

    private val activity = delegate as? Activity
    private var sensorsFound = mutableSetOf<BluetoothDevice>()
    private val handler = Handler()
    private var scanner = BluetoothLeScannerCompat.getScanner()
    private var isScanning = false

   // private val requestMultiplePermissions =
   //     registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
   //         permissions.entries.forEach {
   //             Log.d("test006", "${it.key} = ${it.value}")
   //         }
   //     }
    fun shouldStartDiscovery() {
        if (Appl.context().packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)) {
            activity?.let { activity ->
                activity.registerReceiver(broadcastReceiver, IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED))

                if (Build.VERSION.SDK_INT >= 23) {
                    if (ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                        scanBleDevices(true)
                    } else {

                        //check android12+
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                          //  requestMultiplePermissions.launch(arrayOf(
                          //      Manifest.permission.BLUETOOTH_SCAN,
                          //      Manifest.permission.BLUETOOTH_CONNECT))
                            ActivityCompat.requestPermissions(
                                activity,
                                arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_ADMIN),
                                1
                            )
                        }
                        else {
                            Utils.askForAccessFineLocationPermission(activity)
                        }
                    }
                } else {
                    scanBleDevices(true)
                }
            }
        } else {
            activity?.let {
                Toast.makeText(it, R.string.bluetooth_le_not_supported, Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun stopAndKillDiscovery() {
        sensorsFound.clear()
        scanBleDevices(false)
        activity?.unregisterReceiver(broadcastReceiver)
        instance = null
    }

    fun stopDiscovery() {
        scanBleDevices(false)
    }

    private val callback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device
            if (!sensorsFound.map { it.name }.contains(device.name)) {
                sensorsFound.add(device)
                delegate.setFoundSensors(sensorsFound)
            }
        }

        override fun onScanFailed(errorCode: Int) {
            Log.e("SCAN_FAILED", errorCode.toString())
        }
    }

    private fun scanBleDevices(enable: Boolean) {
        val filter = ScanFilter.Builder()
                .setServiceUuid(ParcelUuid(BluetoothUtils.serviceUUID))
                .build()

        val settings = ScanSettings.Builder()
                .setCallbackType(ScanSettings.CALLBACK_TYPE_ALL_MATCHES)
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .setUseHardwareBatchingIfSupported(false)
                .build()

        fun startScanning() {
            delegate.discoveryStarted()
            sensorsFound.clear()
            delegate.setFoundSensors(emptySet())
            isScanning = true
            scanner.startScan(listOf(filter), settings, callback)
        }

        fun stopScanning() {
            handler.removeCallbacksAndMessages(null)
            delegate.discoveryFinished()
            isScanning = false
            scanner.stopScan(callback)
        }

        when (enable) {
            true -> {
                if (isScanning) {
                    stopScanning()
                }
                handler.postDelayed({ stopScanning() }, SCAN_PERIOD)
                startScanning()
            }
            false -> stopScanning()
        }
    }

    private fun interruptScanning() {
        handler.removeCallbacksAndMessages(null)
        delegate.discoveryFinished()
        isScanning = false
        scanner.stopScan(callback)
        sensorsFound.clear()
        delegate.setFoundSensors(emptySet())
    }

    private val broadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent?.let {
                val state = it.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.STATE_OFF)
                val prevState = it.getIntExtra(BluetoothAdapter.EXTRA_PREVIOUS_STATE, BluetoothAdapter.STATE_OFF)
                when (state) {
                    BluetoothAdapter.STATE_ON -> {
                        if (prevState != BluetoothAdapter.STATE_ON && prevState == BluetoothAdapter.STATE_TURNING_ON) {
                            scanBleDevices(true)
                        }
                    }
                    BluetoothAdapter.STATE_OFF -> {
                        if (prevState != BluetoothAdapter.STATE_OFF && prevState == BluetoothAdapter.STATE_TURNING_OFF) {
                            interruptScanning()
                        }
                    }
                }
            }
        }
    }
}