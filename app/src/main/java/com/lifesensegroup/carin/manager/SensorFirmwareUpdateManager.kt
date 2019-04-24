package com.lifesensegroup.carin.manager

import android.content.res.Resources
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.dfu.DfuService
import com.lifesensegroup.carin.dfu.MyDfuProgressListenerAdapter
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.interfaces.ShowProgress
import com.lifesensegroup.carin.model.App
import no.nordicsemi.android.dfu.DfuBaseService
import no.nordicsemi.android.dfu.DfuServiceController
import no.nordicsemi.android.dfu.DfuServiceInitiator
import no.nordicsemi.android.dfu.DfuServiceListenerHelper
import org.jetbrains.anko.doAsync
import org.jetbrains.anko.uiThread
import java.io.*

object SensorFirmwareUpdateManager {

    private const val fwFileName = "ble_app_V270_adv.hex"
    private var tempFilePath = ""
    var dfuServiceController: DfuServiceController? = null

    @Throws(Resources.NotFoundException::class)
    private fun copyFirmwareFileFromAssetToCache() {
        val inputStream = App.context().resources.openRawResource(R.raw.ble_app_v270_adv)
        val tempFile = File(App.context().cacheDir, fwFileName)
        tempFilePath = tempFile.absolutePath
        val outputStream = FileOutputStream(tempFile)
        inputStream.copyTo(outputStream)
    }

    fun updateFW(alert: ShowProgress?) {
        doAsync {
            copyFirmwareFileFromAssetToCache()
            uiThread {
                dfuServiceController = DfuServiceInitiator(SettingsManager.instance.get(Setting.StringType.SensorAddress))
                        .setDeviceName(SettingsManager.instance.get(Setting.StringType.SensorName))
                        .setKeepBond(true)
                        .setForceDfu(true)
                        .setPacketsReceiptNotificationsEnabled(true)
                        .setPacketsReceiptNotificationsValue(12)
                        .setUnsafeExperimentalButtonlessServiceInSecureDfuEnabled(true)
                        .setBinOrHex(DfuBaseService.TYPE_APPLICATION, null, tempFilePath)
                        .setInitFile(null, null)
                        .start(App.context(), DfuService::class.java)
                DfuServiceListenerHelper.registerProgressListener(App.context(), MyDfuProgressListenerAdapter(alert))
            }
        }
    }

    fun abortUpdate() {
        dfuServiceController?.abort()
    }
}