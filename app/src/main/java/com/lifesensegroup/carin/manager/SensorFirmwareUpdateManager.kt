package com.lifesensegroup.carin.manager

import android.content.res.Resources
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.dfu.DfuService
import com.lifesensegroup.carin.dfu.MyDfuProgressListenerAdapter
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.interfaces.UpdateAlert
import com.lifesensegroup.carin.model.Appl
import kotlinx.coroutines.*
import no.nordicsemi.android.dfu.DfuBaseService
import no.nordicsemi.android.dfu.DfuServiceController
import no.nordicsemi.android.dfu.DfuServiceInitiator
import no.nordicsemi.android.dfu.DfuServiceListenerHelper
import java.io.*

object SensorFirmwareUpdateManager {

    const val sensorFirmwareVersionInPackage = 272
    private const val fwFileName = "ble_app_v272.hex"
    private var tempFilePath = ""
    private var dfuServiceController: DfuServiceController? = null

    @Throws(Resources.NotFoundException::class)
    private suspend fun copyFirmwareFileFromAssetToCache() = withContext(Dispatchers.IO) {
        val inputStream = Appl.context().resources.openRawResource(R.raw.ble_app_v272)
        val tempFile = File(Appl.context().cacheDir, fwFileName)
        tempFilePath = tempFile.absolutePath
        FileOutputStream(tempFile).use { outputStream ->
            inputStream.copyTo(outputStream)
        }
    }

    fun updateFW(alert: UpdateAlert?) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                copyFirmwareFileFromAssetToCache() // Copies the firmware file in the background
                dfuServiceController = DfuServiceInitiator(
                    SettingsManager.instance.get(Setting.StringType.SensorAddress)
                )
                    .setDeviceName(SettingsManager.instance.get(Setting.StringType.SensorName))
                    .setKeepBond(true)
                    .setForceDfu(true)
                    .setPacketsReceiptNotificationsEnabled(true)
                    .setPacketsReceiptNotificationsValue(12)
                    .setUnsafeExperimentalButtonlessServiceInSecureDfuEnabled(true)
                    .setBinOrHex(DfuBaseService.TYPE_APPLICATION, null, tempFilePath)
                    .setInitFile(null, null)
                    .start(Appl.context(), DfuService::class.java)

                DfuServiceListenerHelper.registerProgressListener(
                    Appl.context(),
                    MyDfuProgressListenerAdapter(alert)
                )
            } catch (e: Exception) {
                e.printStackTrace()
               // alert?.onError(e.message ?: "Unknown error occurred during firmware update")
            }
        }
    }

    fun sensorUpdateAvailable(): Boolean {
        return SettingsManager.instance.get(Setting.IntType.SensorFirmwareVersion).let {
            it != 0 && it < sensorFirmwareVersionInPackage
        }
    }

    fun sensorUpdateVersions(): Pair<Int, Int> {
        val oldVersion = SettingsManager.instance.get(Setting.IntType.SensorFirmwareVersion)
        val newVersion = sensorFirmwareVersionInPackage
        return Pair(oldVersion, newVersion)
    }
}
