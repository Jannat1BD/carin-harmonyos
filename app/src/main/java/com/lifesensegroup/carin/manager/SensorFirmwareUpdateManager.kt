package com.lifesensegroup.carin.manager

import android.content.res.Resources
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.dfu.DfuService
import com.lifesensegroup.carin.dfu.MyDfuProgressListenerAdapter
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.model.App
import no.nordicsemi.android.dfu.DfuBaseService
import no.nordicsemi.android.dfu.DfuServiceInitiator
import no.nordicsemi.android.dfu.DfuServiceListenerHelper
import org.jetbrains.anko.doAsync
import org.jetbrains.anko.uiThread
import java.io.*

object SensorFirmwareUpdateManager {

    private const val fwFilePath = "raw/"
    private const val fwFileName = "ble_app_V270_adv.hex"

    @Throws(Resources.NotFoundException::class)
    private fun copyFirmwareFileFromAssetToCache() {
        App.context().resources.openRawResource(R.raw.ble_app_v270_adv).copyTo(FileOutputStream(File(App.context().cacheDir, fwFileName), false), DEFAULT_BUFFER_SIZE)
        //App.context().assets.open(fwFilePath + fwFileName).copyTo(FileOutputStream(File(App.context().cacheDir, fwFileName), false), DEFAULT_BUFFER_SIZE)
    }

    fun updateFW() {
        doAsync {
            copyFirmwareFileFromAssetToCache()
            uiThread {
                DfuServiceInitiator(SettingsManager.instance.get(Setting.StringType.SensorAddress))
                        .setDeviceName(SettingsManager.instance.get(Setting.StringType.SensorName))
                        .setKeepBond(true)
                        .setForceDfu(true)
                        .setPacketsReceiptNotificationsEnabled(true)
                        .setPacketsReceiptNotificationsValue(12)
                        .setUnsafeExperimentalButtonlessServiceInSecureDfuEnabled(true)
                        .setBinOrHex(DfuBaseService.TYPE_APPLICATION, null, fwFileName)
                        .setInitFile(null, null)
                        //.setZip(App.context().cacheDir.path + "/" + fwFileName)
                        .start(App.context(), DfuService::class.java)
                DfuServiceListenerHelper.registerProgressListener(App.context(), MyDfuProgressListenerAdapter())
            }
        }
    }
}