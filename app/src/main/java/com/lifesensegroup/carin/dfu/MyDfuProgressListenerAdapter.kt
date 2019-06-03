package com.lifesensegroup.carin.dfu

import android.util.Log
import com.lifesensegroup.carin.enumeration.SensorUpdateResult
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.interfaces.UpdateAlert
import com.lifesensegroup.carin.manager.SensorFirmwareUpdateManager
import com.lifesensegroup.carin.manager.SensorManager
import com.lifesensegroup.carin.manager.SettingsManager
import no.nordicsemi.android.dfu.DfuProgressListenerAdapter

class MyDfuProgressListenerAdapter(private val alert: UpdateAlert?) : DfuProgressListenerAdapter() {

    private val TAG = "DFU"

    override fun onDeviceConnecting(deviceAddress: String) {
        super.onDeviceConnecting(deviceAddress)
        Log.d(TAG, "connecting")
    }

    override fun onDfuProcessStarting(deviceAddress: String) {
        super.onDfuProcessStarting(deviceAddress)
        Log.d(TAG, "starting")
    }

    override fun onEnablingDfuMode(deviceAddress: String) {
        super.onEnablingDfuMode(deviceAddress)
        Log.d(TAG, "enabling DFU")
    }

    override fun onFirmwareValidating(deviceAddress: String) {
        super.onFirmwareValidating(deviceAddress)
        Log.d(TAG, "validating")
    }

    override fun onDeviceDisconnecting(deviceAddress: String?) {
        super.onDeviceDisconnecting(deviceAddress)
        Log.d(TAG, "disconnecting")
    }

    override fun onDfuCompleted(deviceAddress: String) {
        super.onDfuCompleted(deviceAddress)
        Log.d(TAG, "completed")
        SettingsManager.instance.set(Setting.IntType.SensorFirmwareVersion, SensorFirmwareUpdateManager.sensorFirmwareVersionInPackage)
        alert?.dismissWith(SensorUpdateResult.Completed)
        SensorManager.getInstance().sendGoToFirmwareUpdate = 0
        SettingsManager.instance.set(Setting.IntType.ExpectedEvent, 1)
        SensorManager.getInstance().connectToMySensor()
    }

    override fun onDfuAborted(deviceAddress: String) {
        super.onDfuAborted(deviceAddress)
        Log.d(TAG, "aborted")
        alert?.dismissWith(SensorUpdateResult.Aborted)
        SensorManager.getInstance().sendGoToFirmwareUpdate = 0
        SensorManager.getInstance().connectToMySensor()
    }

    override fun onProgressChanged(deviceAddress: String, percent: Int, speed: Float, avgSpeed: Float, currentPart: Int, partsTotal: Int) {
        super.onProgressChanged(deviceAddress, percent, speed, avgSpeed, currentPart, partsTotal)
        Log.d(TAG, "progress changed: $percent")
        alert?.onProgressChanged(percent)
    }

    override fun onError(deviceAddress: String, error: Int, errorType: Int, message: String?) {
        super.onError(deviceAddress, error, errorType, message)
        Log.d(TAG, "error")
        alert?.dismissWith(SensorUpdateResult.Error)
        SensorManager.getInstance().sendGoToFirmwareUpdate = 0
        SensorManager.getInstance().connectToMySensor()
    }
}