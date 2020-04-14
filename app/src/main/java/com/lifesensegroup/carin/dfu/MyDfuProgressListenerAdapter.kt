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

    private val tag = "DFU"

    override fun onDeviceConnecting(deviceAddress: String) {
        Log.d(tag, "connecting")
    }

    override fun onDfuProcessStarting(deviceAddress: String) {
        Log.d(tag, "starting")
    }

    override fun onEnablingDfuMode(deviceAddress: String) {
        Log.d(tag, "enabling DFU")
    }

    override fun onFirmwareValidating(deviceAddress: String) {
        Log.d(tag, "validating")
    }

    override fun onDeviceDisconnecting(deviceAddress: String?) {
        Log.d(tag, "disconnecting")
    }

    override fun onDfuCompleted(deviceAddress: String) {
        Log.d(tag, "completed")
        SettingsManager.instance.set(Setting.IntType.SensorFirmwareVersion, SensorFirmwareUpdateManager.sensorFirmwareVersionInPackage)
        alert?.dismissWith(SensorUpdateResult.Completed)
        SensorManager.getInstance().sendGoToFirmwareUpdate = 0
        SettingsManager.instance.set(Setting.IntType.ExpectedEvent, 1)
        SensorManager.getInstance().connectToMySensor()
    }

    override fun onDfuAborted(deviceAddress: String) {
        Log.d(tag, "aborted")
        alert?.dismissWith(SensorUpdateResult.Aborted)
        SensorManager.getInstance().sendGoToFirmwareUpdate = 0
        SensorManager.getInstance().connectToMySensor()
    }

    override fun onProgressChanged(deviceAddress: String, percent: Int, speed: Float, avgSpeed: Float, currentPart: Int, partsTotal: Int) {
        Log.d(tag, "progress changed: $percent")
        alert?.onProgressChanged(percent)
    }

    override fun onError(deviceAddress: String, error: Int, errorType: Int, message: String?) {
        Log.d(tag, "ERROR: $message")
        alert?.dismissWith(SensorUpdateResult.Error)
        SensorManager.getInstance().sendGoToFirmwareUpdate = 0
        SensorManager.getInstance().connectToMySensor()
    }
}