package com.lifesensegroup.carin.view

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.*
import com.lifesensegroup.carin.manager.*
import com.lifesensegroup.carin.model.App
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.customized
import com.lifesensegroup.carin.util.offsetFrom
import io.realm.Sort
import kotlinx.android.synthetic.main.activity_settings.*
import org.jetbrains.anko.sdk25.coroutines.onClick
import org.jetbrains.anko.startActivity
import org.jetbrains.anko.toast
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.*

class SettingsActivity : AppCompatActivity() {

    private var broadcastReceiver: BroadcastReceiver? = null

    private lateinit var currentNotificationsSettings: NotificationFilter

    private data class NotificationsSettingComponent(val type: NotificationFilter, val button: AppCompatButton, val imgCheck: AppCompatImageView)

    private lateinit var notificationsSettingsComponents : List<NotificationsSettingComponent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        currentNotificationsSettings = NotificationFilter.from(SettingsManager.instance.get(Setting.IntType.NotificationFilter))

        notificationsSettingsComponents = listOf(
                NotificationsSettingComponent(NotificationFilter.ALL, btnSendAllNotifs, imgAllNotificationsCheck),
                NotificationsSettingComponent(NotificationFilter.MEASURING_DAY, btnSendMeasureDayNotifs, imgMeasuringDayNotificationsCheck),
                NotificationsSettingComponent(NotificationFilter.NONE, btnKeepItQuiet, imgKeepItQuietCheck)
        )

        setNotificationsFilterStatus()
        setButtonsListeners()
    }

    override fun onResume() {
        super.onResume()

        setConnectionStatusBroadcastReceiver()
        checkSensorConnectivity()
        setStopMeasuringMask()
        setSensorDidSyncTime()
    }

    override fun onPause() {
        super.onPause()
        broadcastReceiver?.let {
            LocalBroadcastManager.getInstance(this).unregisterReceiver(it)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == RequestCode.REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSIONS.value) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                try {
                    saveAndSendSummary()
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun setNotificationsFilterStatus() {
        clearCheckBoxes()
        val checkToShow =
                notificationsSettingsComponents.first { it.type == currentNotificationsSettings }.imgCheck
        checkToShow.visibility = View.VISIBLE
    }

    private fun setButtonsListeners() {
        btnClose.onClick { finish() }
        btnAbout.onClick { startActivity<AboutActivity>() }
        btnStopMeasure.onClick { cancelMeasure() }
        btnSendSummary.onClick { sendSummary() }
        btnSendAllNotifs.onClick { setNotificationsFilter(NotificationFilter.ALL) }
        btnSendMeasureDayNotifs.onClick { setNotificationsFilter(NotificationFilter.MEASURING_DAY) }
        btnKeepItQuiet.onClick { setNotificationsFilter(NotificationFilter.NONE) }
    }

    private fun clearCheckBoxes() {
        imgAllNotificationsCheck.visibility = View.INVISIBLE
        imgMeasuringDayNotificationsCheck.visibility = View.INVISIBLE
        imgKeepItQuietCheck.visibility = View.INVISIBLE
    }

    private fun setNotificationsFilter(newNotificationFilter: NotificationFilter) {
        if (currentNotificationsSettings != newNotificationFilter) {
            currentNotificationsSettings = newNotificationFilter
            setNotificationsFilterStatus()
            SettingsManager.instance.set(Setting.IntType.NotificationFilter, currentNotificationsSettings.intValue)
        }
    }

    private fun sendSummary() {
        if ((ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) && Build.VERSION.SDK_INT >= 23) {
            Utils.askForWriteExternalStoragePermission(this)
        } else {
            try {
                saveAndSendSummary()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    private fun saveAndSendSummary() {
        val state = Environment.getExternalStorageState()
        if (Environment.MEDIA_MOUNTED != state) {
            toast("External Storage is not available, please unplug the USB cable from your smartphone")
            return
        }

        if (DBManager.instance.getCycles(Sort.ASCENDING).isEmpty()) {
            toast(R.string.no_data_to_save)
            return
        }

        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "*/*"

        val csv = DBManager.instance.exportDataToCSV()
        SettingsManager.instance.get(Setting.StringType.Email).takeIf { it.isNotBlank() }?.let {
            intent.putExtra(Intent.EXTRA_EMAIL, arrayOf(it))
        }
        val emailSubject = resources.getString(R.string.email_subject)
        intent.putExtra(Intent.EXTRA_SUBJECT, emailSubject)
        val publicDir = File(Environment.getExternalStorageDirectory(), resources.getString(R.string.app_short_name))
        if (!publicDir.exists()) {
            publicDir.mkdirs()
        }

        val date = Utils.dateFormatYMDhms.format(Date())
        val attachmentName = resources.getString(R.string.email_attachment_name) + date + ".csv"
        val attachment = File(publicDir, attachmentName)
        attachment.createNewFile()

        val outputStream = FileOutputStream(attachment)
        outputStream.write(csv.toByteArray())
        outputStream.close()

        val attachmentUri = FileProvider.getUriForFile(this, "$packageName.provider", attachment)
        intent.putExtra(Intent.EXTRA_STREAM, attachmentUri)

        if (intent.resolveActivity(packageManager) != null) {
            startActivityForResult(intent, RequestCode.SEND_SUMMARY.value)
        }
    }

    private fun cancelMeasure() {
        DBManager.instance.getLastCycle()?.let { measuringDay ->
            if (measuringDay.isFinished) {
                toast(R.string.no_measuring)
            } else {
                val alertDialog = AlertDialog.Builder(this)
                        .setTitle(R.string.cancel_measuring_day)
                        .setMessage(R.string.cancel_measuring_day_confirmation_message)
                        .setPositiveButton(R.string.cancel_measurement) { _, _ ->
                            measuringDay.number?.let { measuringDayNumber ->
                                DBManager.instance.createDBEntry(DBEntryType.MeasuringDayStopped, measuringDayNumber, Date(), "")
                                DBManager.instance.removeCycle(measuringDayNumber)
                                SettingsManager.instance.decreaseLastCycleNumber()
                                NotificationsManager.getInstance().cancelAllAlarms(App.context())
                                stopMeasureMask.visibility = View.VISIBLE
                                SensorManager.getInstance().interruptCommunication()
                            }
                        }
                        .setNegativeButton(R.string.keep_measuring, null)
                        .setCancelable(true)
                        .show()
                alertDialog.customized()
                alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(resources.getColor(android.R.color.holo_red_light))
            }
        } ?: toast(R.string.no_measuring)
    }

    private fun setStopMeasuringMask() {
        stopMeasureMask.visibility = if (CycleManager.instance.isMeasuring()) {
            View.GONE
        } else {
            View.VISIBLE
        }
    }

    private fun setConnectionStatusBroadcastReceiver() {
        broadcastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                checkSensorConnectivity()
            }
        }
        LocalBroadcastManager.getInstance(this).registerReceiver(broadcastReceiver!!, IntentFilter(Broadcast.CONNECTION_STATUS_CHANGED.name))
    }

    private fun checkSensorConnectivity() {
        tvConnectionStatus.text = if (SensorManager.getInstance().isConnected) {
            resources.getText(R.string.connected)
        } else {
            resources.getText(R.string.not_connected)
        }
        setSensorDidSyncTime()
    }

    private fun setSensorDidSyncTime() {
        if (SensorManager.getInstance().isConnected) {
            tvLastTimeSynced.visibility = View.GONE
        }

        tvLastTimeSynced.text = SettingsManager.instance.get(Setting.DateType.LastTimeDidSensorSync)?.let { date ->
            Date().offsetFrom(date)?.let { dateComponent ->
                String.format(resources.getString(R.string.last_time_synced), dateComponent.value, dateComponent.timeUnit)
            }
        } ?: resources.getString(R.string.never_linked)
    }

}