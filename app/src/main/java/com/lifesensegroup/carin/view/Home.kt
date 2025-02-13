package com.lifesensegroup.carin.view

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.Broadcast
import com.lifesensegroup.carin.enumeration.MeasuringState
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.*
import com.lifesensegroup.carin.model.Appl
import com.lifesensegroup.carin.util.Testing
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.customized
import com.lifesensegroup.carin.view.fragment.QualityOfLifeFragment
import kotlinx.android.synthetic.main.activity_home.*
import kotlinx.coroutines.*

class Home : AppCompatActivity() {

    private var connectionStatusBroadcastReceiver: BroadcastReceiver? = null
    private var syncStatusBroadcastReceiver: BroadcastReceiver? = null
    private var qualityOfLifeFragment: QualityOfLifeFragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        Utils.askForAccessFineLocationPermission(this)
        NotificationsManager.getInstance().init(Appl.context())

        setButtonsListeners()

        fabStartMeasuring.setContent(resources.getString(R.string.start_measuring).toUpperCase())
        ResourcesCompat.getFont(this, R.font.futura_std_heavy)?.let { font ->
            fabStartMeasuring.setTypeface(font)
        }
    }

    override fun onStart() {
        super.onStart()

        setConnectionStatusBroadcastReceiver()
        setSyncStatusBroadcastReceiver()
        setUISensorConnected()
        CycleManager.instance.finishCyclesIfNeeded()
        SensorManager.getInstance().setSensorCommunication(false)
        setUISyncStatus("", false)
        setSensorCycleStatus()

        if (CycleManager.instance.isMeasuring()) {
            btnSync.visibility = View.INVISIBLE
        } else {
            btnSync.visibility = View.VISIBLE
        }
    }

    override fun onResume() {
        super.onResume()
        showQualityOfLifeDialogIfNeeded()

        btnSync.visibility = if (CycleManager.instance.isMeasuring()) {
            View.INVISIBLE
        } else {
            View.VISIBLE
        }
    }

    private fun showQualityOfLifeDialogIfNeeded() {
        qualityOfLifeFragment?.let {
            if (it.isVisible) return
        }

        val startOfProgram = true // Always assume it's the start since we're not storing data

        if ((startOfProgram && !SettingsManager.instance.get(Setting.BooleanType.DidShowQualityOfLifeDialogStart)) ||
            (!startOfProgram && !SettingsManager.instance.get(Setting.BooleanType.DidShowQualityOfLifeDialogEnd))
        ) {
            qualityOfLifeFragment = QualityOfLifeFragment(startOfProgram)
            qualityOfLifeFragment?.show(supportFragmentManager, "qualityOfLife")
        }
    }

    override fun onStop() {
        super.onStop()
        connectionStatusBroadcastReceiver?.let {
            LocalBroadcastManager.getInstance(this).unregisterReceiver(it)
        }
        syncStatusBroadcastReceiver?.let {
            LocalBroadcastManager.getInstance(this).unregisterReceiver(it)
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            setFABState()
            setProgressChartDefault()
        }
    }

    private fun setSensorCycleStatus() {
        if (!CycleManager.instance.isMeasuring()) {
            CycleManager.instance.stopCycleForSensor()
        }
    }

    private fun setButtonsListeners() {
        btnSync.setOnClickListener {
            if (!CycleManager.instance.isMeasuring()) {
                Utils.showStartSyncDialog(this@Home)
            }
        }
        btnSync.background = null
        btnSettings.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }
        btnTutorial.setOnClickListener { startActivity(Intent(this, VideoTutorials::class.java)) }
        btnAddDrink.setOnClickListener {
            if (CycleManager.instance.isMeasuring()) {
                startActivity(Intent(this, AddDrink::class.java))
            } else {
                AlertDialog.Builder(this)
                    .setTitle(R.string.not_now)
                    .setMessage(R.string.log_drinks_while_measuring)
                    .setPositiveButton(R.string.got_it) { dialog, _ -> dialog.dismiss() }
                    .show()
                    .customized()
            }
        }
        btnMeasure.setOnClickListener {
            startActivity(Intent(this, MeasureActivity::class.java))
        }
        btnCalendar.setOnClickListener {
            startActivity(Intent(this, CycleCalendar::class.java))
        }
        btnExercise.setOnClickListener {
            if (Utils.isConnectedToInternet()) {
           //     startActivity(Intent(this, ExercisesActivity::class.java))
            } else {
             //   Utils.showToast(this, getString(R.string.internet_connection_required))
            }
        }
        fabStartMeasuring.setOnClickListener {
            btnSync.visibility = View.INVISIBLE
            Utils.showStartMeasuringDialog(this@Home)
        }
    }

    private fun setProgressChartDefault() {
        progressDonut.progress = 0
        tvProgress.text = ""
    }

    private fun setFABState() {
        when (CycleManager.instance.getMeasuringState()) {
            MeasuringState.ShouldMeasure -> {
                with(fabStartMeasuring) {
                    visibility = View.VISIBLE
                    elevation = 2f
                    setBackgroundButtonColor(resources.getColor(R.color.persianGreen))
                    setOnClickListener { Utils.showStartMeasuringDialog(this@Home) }
                }
            }
            MeasuringState.ShouldNotMeasure -> {
                with(fabStartMeasuring) {
                    visibility = View.VISIBLE
                    elevation = 0f
                    setBackgroundButtonColor(resources.getColor(R.color.grey226))
                    setOnClickListener { Utils.showShouldNotMeasureDialog(this@Home) }
                }
            }
            MeasuringState.Measuring -> fabStartMeasuring.visibility = View.GONE
        }
    }

    private fun setConnectionStatusBroadcastReceiver() {
        connectionStatusBroadcastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                setUISensorConnected()
            }
        }
        val intentFilter = IntentFilter(Broadcast.CONNECTION_STATUS_CHANGED.name)
        LocalBroadcastManager.getInstance(this).registerReceiver(connectionStatusBroadcastReceiver!!, intentFilter)
    }

    private fun setUISensorConnected() {
        imgConnected.visibility = if (SensorManager.getInstance().isConnected) View.VISIBLE else View.INVISIBLE
    }

    private fun setSyncStatusBroadcastReceiver() {
        syncStatusBroadcastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val eventInfo = intent?.getStringExtra("eventInfo").toString()
                val txt = when (eventInfo) {
                    "looking for sensors" -> getString(R.string.looking_for_sensors)
                    "synchronizing_with_the_sensor" -> getString(R.string.synchronizing_with_the_sensor)
                    else -> eventInfo
                }
                setUISyncStatus(txt, eventInfo != "lasttimesynced")
            }
        }
        val intentFilter = IntentFilter(Broadcast.SYNCING_STATUS_CHANGED.name)
        LocalBroadcastManager.getInstance(this).registerReceiver(syncStatusBroadcastReceiver!!, intentFilter)
    }

    private fun setUISyncStatus(txt: String, blink: Boolean) {
        tvSyncStatus.visibility = View.VISIBLE
        if (blink) {
            tvSyncStatus.startAnimation(android.view.animation.AnimationUtils.loadAnimation(this, R.anim.blink))
        } else {
            tvSyncStatus.clearAnimation()
        }
        tvSyncStatus.text = txt
    }
}
