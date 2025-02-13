package com.lifesensegroup.carin.view

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.*
import com.lifesensegroup.carin.manager.*
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.offsetFrom
import kotlinx.android.synthetic.main.activity_settings.*
import java.util.*

class SettingsActivity : AppCompatActivity() {

    private var broadcastReceiver: BroadcastReceiver? = null
    private lateinit var currentNotificationsSettings: NotificationFilter

    private data class NotificationsSettingComponent(
        val type: NotificationFilter,
        val button: AppCompatButton,
        val imgCheck: AppCompatImageView
    )

    private lateinit var notificationsSettingsComponents: List<NotificationsSettingComponent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        currentNotificationsSettings =
            NotificationFilter.from(SettingsManager.instance.get(Setting.IntType.NotificationFilter))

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
        setSensorDidSyncTime()
    }

    override fun onPause() {
        super.onPause()
        broadcastReceiver?.let {
            LocalBroadcastManager.getInstance(this).unregisterReceiver(it)
        }
    }

    private fun setButtonsListeners() {
        btnClose.setOnClickListener { finish() }
        btnAbout.setOnClickListener { startActivity(Intent(this, AboutActivity::class.java)) }
        btnSendAllNotifs.setOnClickListener { setNotificationsFilter(NotificationFilter.ALL) }
        btnSendMeasureDayNotifs.setOnClickListener { setNotificationsFilter(NotificationFilter.MEASURING_DAY) }
        btnKeepItQuiet.setOnClickListener { setNotificationsFilter(NotificationFilter.NONE) }
    }

    private fun setNotificationsFilterStatus() {
        clearCheckBoxes()
        val checkToShow = notificationsSettingsComponents
            .first { it.type == currentNotificationsSettings }.imgCheck
        checkToShow.visibility = View.VISIBLE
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

    private fun setConnectionStatusBroadcastReceiver() {
        broadcastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                checkSensorConnectivity()
            }
        }
        LocalBroadcastManager.getInstance(this).registerReceiver(
            broadcastReceiver!!, IntentFilter(Broadcast.CONNECTION_STATUS_CHANGED.name)
        )
    }

    private fun checkSensorConnectivity() {
        tvConnectionStatus.text = if (SensorManager.getInstance().isConnected) {
            getString(R.string.connected)
        } else {
            getString(R.string.not_connected)
        }
        setSensorDidSyncTime()
    }

    private fun setSensorDidSyncTime() {
        tvLastTimeSynced.text = SettingsManager.instance.get(Setting.DateType.LastTimeDidSensorSync)?.let { date ->
            Date().offsetFrom(date)?.let { dateComponent ->
                String.format(getString(R.string.last_time_synced), dateComponent.value, dateComponent.timeUnit)
            }
        } ?: getString(R.string.never_linked)
    }
}
