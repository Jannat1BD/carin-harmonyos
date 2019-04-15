package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.dfu.DfuService
import com.lifesensegroup.carin.dfu.MyDfuProgressListenerAdapter
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.model.App
import no.nordicsemi.android.dfu.DfuServiceInitiator
import no.nordicsemi.android.dfu.DfuServiceListenerHelper
import java.io.*

object SensorFirmwareUpdateManager {

    private const val fwFilePath = "raw/"
    private const val fwFileName = "ble_app_V266_tasmanie.hex"

    @Throws(IOException::class)
    private fun copyFirmwareFileFromAssetToCache() {
        App.context().assets.open(fwFilePath + fwFileName).copyTo(FileOutputStream(File(App.context().cacheDir, fwFileName), false), DEFAULT_BUFFER_SIZE)
    }

    fun updateFW() {
        copyFirmwareFileFromAssetToCache()
        DfuServiceInitiator(SettingsManager.instance.get(Setting.StringType.SensorAddress))
                .setDeviceName(SettingsManager.instance.get(Setting.StringType.SensorName))
                .setKeepBond(true)
                .setForceDfu(true)
                .setPacketsReceiptNotificationsEnabled(true)
                .setPacketsReceiptNotificationsValue(12)
                .setUnsafeExperimentalButtonlessServiceInSecureDfuEnabled(true)
                .setZip(App.context().cacheDir.path + "/" + fwFileName)
                .start(App.context(), DfuService::class.java)
        DfuServiceListenerHelper.registerProgressListener(App.context(), MyDfuProgressListenerAdapter())
    }
}