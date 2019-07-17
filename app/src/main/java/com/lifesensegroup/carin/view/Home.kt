package com.lifesensegroup.carin.view

import android.content.*
import android.os.Bundle
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import android.view.View
import androidx.core.content.res.ResourcesCompat
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.Broadcast
import com.lifesensegroup.carin.enumeration.MeasuringState
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.*
import com.lifesensegroup.carin.model.App
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.customized
import com.lifesensegroup.carin.view.fragment.QualityOfLifeFragment
import kotlinx.android.synthetic.main.activity_home.*
import org.jetbrains.anko.*
import java.util.*

class Home : AppCompatActivity() {

    private var connectionStatusBroadcastReceiver: BroadcastReceiver? = null
    private var syncStatusBroadcastReceiver: BroadcastReceiver? = null

    private var qualityOfLifeFragment: QualityOfLifeFragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        Utils.askForAccessCoarseLocationPermission(this)

        if(!SensorManager.getInstance().bluetoothManagerIsInitialized()){
            SensorManager.getInstance().init()
        }

        NotificationsManager.getInstance().init(App.context())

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
        SensorManager.getInstance().setSensorCommunication()
        setUISyncStatus()
        setSensorCycleStatus()
        askToUpdateSensorIfNeeded()

        // TODO disable when not testing Database! (to avoid fake logs)
        DataManager.instance.shouldSendLogsToDB()
    }

    override fun onResume() {
        super.onResume()

        showQualityOfLifeDialogIfNeeded()
    }

    private fun showQualityOfLifeDialogIfNeeded() {
        qualityOfLifeFragment?.let {
            if (it.isVisible) {
                return
            }
        }

        var startOfProgram : Boolean? = null

        DBManager.instance.getLastCycle()?.let { cycle ->
            if (cycle.number!! == 0) {
                startOfProgram = true
            } else if (cycle.number!! >= 8) {
                startOfProgram = false
            }
        } ?: run {
            startOfProgram = true
        }

        startOfProgram?.let { start ->
            if ((start && !SettingsManager.instance.get(Setting.BooleanType.DidShowQualityOfLifeDialogStart)) || (!start && !SettingsManager.instance.get(Setting.BooleanType.DidShowQualityOfLifeDialogEnd))) {
                qualityOfLifeFragment = QualityOfLifeFragment(start)
                qualityOfLifeFragment?.show(supportFragmentManager, "qualityOfLife")
            }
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
            // FRA: I set the charts in a default state -> if it's your first time on the start screen there's no data to show
            if (!SettingsManager.instance.get(Setting.BooleanType.HasEverMeasured)){
                setProgressChartDefault()
            } else {
                setProgressChart()
            }
        }
    }

    private fun setSensorCycleStatus() {
        if (!CycleManager.instance.isMeasuring()) {
            CycleManager.instance.stopCycleForSensor()
        }
    }

    private fun setButtonsListeners(){
        btnSettings.setOnClickListener { startActivity<SettingsActivity>() }
        btnTutorial.setOnClickListener { startActivity<VideoTutorials>() }
        btnAddDrink.setOnClickListener {
            if (CycleManager.instance.isMeasuring()){
                startActivity<AddDrink>()
            } else {
                AlertDialog.Builder(this)
                        .setTitle(R.string.not_now)
                        .setMessage(R.string.log_drinks_while_measuring)
                        .setPositiveButton(R.string.got_it){ dialog,_ -> dialog.dismiss() }
                        .show()
                        .customized()
            }
        }
        btnMeasure.setOnClickListener { startActivity<MeasureActivity>() }
        btnCalendar.setOnClickListener { startActivity<CycleCalendar>() }
        btnExercise.setOnClickListener {
            if (Utils.isConnectedToInternet()){
                startActivity<ExercisesActivity>()
            } else {
                toast(R.string.internet_connection_required)
            }
        }
        fabStartMeasuring.setOnClickListener {
            Utils.showStartMeasuringDialog(this@Home)
        }
    }

    private fun setProgressChartDefault() {
        progressDonut.progress = 0
    }

    // Setting the value of the charts. Dimensions, colors and animationMode are set in the xml.
    private fun setProgressChart(){

        DBManager.instance.getLastFinishedCycle()?.let { lastCycle ->
            lastCycle.number!!.takeIf {
                cycleNumber -> cycleNumber >= 2
            }.run {
                val lastFinishedCycleProgress = lastCycle.progress
                tvProgressInfoPercentage.text = "$lastFinishedCycleProgress%"
                progressDonut.progress = if (lastFinishedCycleProgress != 0) lastFinishedCycleProgress else 1
            }
        }

        val lastCycle = DBManager.instance.getLastFinishedCycle()

        lastCycle?.number?.takeIf { cycleNumber ->
            cycleNumber >= 2
        }?.run {
            val lastFinishedCycleProgress = lastCycle.progress
            tvProgressInfoPercentage.text = "$lastFinishedCycleProgress%"
            progressDonut.progress = if (lastFinishedCycleProgress != 0) lastFinishedCycleProgress else 1
        } ?: run {
            tvProgressInfoPercentage.visibility = View.INVISIBLE
            tvProgressString.text = resources.getString(R.string.progress_not_available)
            progressDonut.progress = 1
        }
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
                askToUpdateSensorIfNeeded()
            }
        }
        val intentFilter = IntentFilter()
        intentFilter.addAction(Broadcast.CONNECTION_STATUS_CHANGED.name)
        LocalBroadcastManager.getInstance(this).registerReceiver(connectionStatusBroadcastReceiver as BroadcastReceiver, intentFilter)
    }

    private fun setUISensorConnected() {
        if (SensorManager.getInstance().isConnected) {
            imgConnected.visibility = View.VISIBLE
        } else {
            imgConnected.visibility = View.INVISIBLE
        }
    }

    private fun setSyncStatusBroadcastReceiver() {
        syncStatusBroadcastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                setUISyncStatus()
            }
        }
        val intentFilter = IntentFilter()
        intentFilter.addAction(Broadcast.SYNCING_STATUS_CHANGED.name)
        LocalBroadcastManager.getInstance(this).registerReceiver(syncStatusBroadcastReceiver as BroadcastReceiver, intentFilter)
    }

    private fun setUISyncStatus() {
        if (SensorManager.getInstance().isReadingOutEvent) {
             tvSyncStatus.visibility = View.VISIBLE
             val blinkAnimation = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.blink)
             tvSyncStatus.startAnimation(blinkAnimation)
        } else {
             tvSyncStatus.clearAnimation()
             tvSyncStatus.visibility = View.INVISIBLE
        }
    }

    private fun askToUpdateSensorIfNeeded() {
        if (SensorFirmwareUpdateManager.sensorUpdateAvailable() && SensorManager.getInstance().isConnected) {
            SettingsManager.instance.get(Setting.DateType.LastTimeDidAskToUpdateSensor)?.let {
                if (Utils.elapsedDaysBetweenDate(1, it, Date())){
                    Utils.showShouldUpdateSensorDialog(this)
                }
            } ?: Utils.showShouldUpdateSensorDialog(this)
        }
    }
}