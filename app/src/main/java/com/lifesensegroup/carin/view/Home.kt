package com.lifesensegroup.carin.view

import android.app.Dialog
import android.content.*
import android.os.Bundle
import android.os.Handler
import android.support.v4.content.LocalBroadcastManager
import android.support.v7.app.AlertDialog
import android.support.v7.app.AppCompatActivity
import android.view.View
import android.widget.Toast
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.Broadcast
import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.*
import com.lifesensegroup.carin.model.App
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.customized
import kotlinx.android.synthetic.main.activity_home.*
import org.jetbrains.anko.startActivity
import org.jetbrains.anko.toast
import java.util.*

class Home : AppCompatActivity() {

    /**
     * PROGRESS DEMO MODE that animates the progress at the start of the Home screen
     */
    private val PROGRESS_DEMO = false

    /**
     * FAB UNLOCKED to freely create cycles without waiting for their end
     */
    private val FAB_UNLOCKED = false

    private var broadcastReceiver: BroadcastReceiver? = null
    private var intentFilter: IntentFilter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        Utils.askForAccessCoarseLocationPermission(this)

        if(!SensorManager.getInstance().bluetoothManagerIsInitialized()){
            SensorManager.getInstance().init(App.context())
        }

        NotificationsManager.getInstance().init(App.context())

        setButtonsListeners()
    }

    override fun onStart() {
        super.onStart()
        // TODO disable when not testing Database! (to avoid fake logs)
        //DataManager.instance.shouldSendLogsToDB()
    }

    override fun onResume() {
        super.onResume()
        setConnectionStatusBroadcastReceiver()
        checkSensorConnectivity()
        CycleManager.instance.finishCyclesIfNeeded()

        // FRA: I set the charts in a default state -> if it's your first time on the start screen there's no data to show
        if (!SettingsManager.instance.get(Setting.BooleanType.HasEverMeasured)){
            setProgressChartDefault()
        } else {
            setProgressChart()
        }

        setFABVisibility()
        SensorManager.getInstance().setSensorCommunication()
    }

    override fun onPause() {
        super.onPause()
        broadcastReceiver?.let {
            LocalBroadcastManager.getInstance(this).unregisterReceiver(it)
        }
    }

    private fun setButtonsListeners(){
        btnSettings.setOnClickListener { startActivity<Settings>() }
        btnTutorial.setOnClickListener { startActivity<VideoTutorials>() }
        btnAddDrink.setOnClickListener {
            if (CycleManager.instance.isMeasuring()){
                startActivity<AddDrink>()
            } else {
                AlertDialog.Builder(this)
                    .setMessage(R.string.log_drinks_while_measuring)
                    .setPositiveButton(R.string.got_it){ dialog,_ -> dialog.dismiss() }
                    .show()
                    .customized()
            }
        }
        btnMeasure.setOnClickListener { startActivity<Measure>() }
        btnCalendar.setOnClickListener { startActivity<CycleCalendar>() }
        btnExercise.setOnClickListener {
            if (Utils.isConnectedToInternet()){
                startActivity<ExercisesActivity>()
            } else {
                toast(R.string.internet_connection_required)
            }
        }
        fabStartMeasure.setOnClickListener {
            if (!SettingsManager.instance.get(Setting.StringType.SensorName).isBlank()) {
                AlertDialog.Builder(this)
                        .setMessage(R.string.start_measuring)
                        .setPositiveButton(R.string.start) { _, _ -> SensorManager.getInstance().startMeasure() }
                        .setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
                        .show()
                        .customized()
            } else {
                Dialog(this)
                AlertDialog.Builder(this)
                        .setMessage(R.string.start_measuring_no_sensor)
                        .setPositiveButton(R.string.pair_and_start) { _,_ -> startActivity<ConnectNewSensor>() }
                        .setNegativeButton(R.string.start_without_sensor) { _,_ -> SensorManager.getInstance().startMeasure() }
                        .setNeutralButton(R.string.cancel) { dialog,_ -> dialog.dismiss() }
                        .show()
                        .customized()
            }
        }
    }

    private fun setFABVisibility() {
        if (FAB_UNLOCKED) {
            fabStartMeasure.show()
            return
        }

        DBManager.instance.getLastCycle()?.let { lastCycle ->
            if (lastCycle.number!! == CycleManager.MAX_MEASURING_DAYS) {
                fabStartMeasure.hide()
                return
            }
        }

        if (CycleManager.instance.isMeasuring()) {
            fabStartMeasure.hide()
        } else {
            fabStartMeasure.show()
        }
    }

    private fun setProgressChartDefault() {
        progressDonut.progress = 0
    }

    // Setting the value of the charts. Dimensions, colors and animationMode are set in the xml.
    // PS: Animation mode doesn't change anything in this case, I think it changes the filling mode when you have an array of values, not just one
    private fun setProgressChart(){
        /////
        if (PROGRESS_DEMO) {
            setAnimatedProgress(0, 100)
            return
        }
        /////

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
/*
    private fun startMeasure(){
        if (SettingsManager.instance.get(Setting.IntType.LastCycleNumber) != 0) {
            DBManager.instance.updateProgressForLastCycle()
        }
        SettingsManager.instance.increaseLastCycleNumber()
        val measuringDayNumber = SettingsManager.instance.get(Setting.IntType.LastCycleNumber)
        DBManager.instance.createCycle(measuringDayNumber, Date())
        DBManager.instance.createDBEntry(DBEntryType.MeasuringDayStarted, measuringDayNumber, Date(), "")
        SettingsManager.instance.set(Setting.IntType.ExpectedEvent, 1)

        NotificationsManager.getInstance().scheduleMeasureDayNotifications(applicationContext)
        NotificationsManager.getInstance().scheduleDailyNotifications(applicationContext)

        if (!SettingsManager.instance.get(Setting.BooleanType.HasEverMeasured)) {
            SettingsManager.instance.set(Setting.BooleanType.HasEverMeasured, true)
        }

        //fabStartMeasure.hide()
        //setProgressChart()
        SensorManager.getInstance().clearAllOutstandingCommands()
        SensorManager.getInstance().setSensorCommunication()
        val epoch = Date().time / 1000
        SensorManager.getInstance().sendTimerValue(epoch)
        SensorManager.getInstance().sendStartCycle(measuringDayNumber)
    }*/

    // FRA: For demo mode
    private fun setAnimatedProgress(startProgress: Int, endProgress: Int) {
        progressDonut.progress = startProgress
        tvProgressInfoPercentage.text = "$startProgress%"

        val handler = Handler()

        val thread = Thread(Runnable {
            var step = startProgress
            try {
                Thread.sleep(2500)
            } catch (e: InterruptedException) {
                e.printStackTrace()
            }

            while (step < endProgress) {
                step += 1
                val newStep = step
                handler.post {
                    progressDonut.progress = newStep
                    tvProgressInfoPercentage.text = "$newStep%"
                }
                try {
                    Thread.sleep(80)
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }

            }
        })
        thread.start()
    }

    private fun setConnectionStatusBroadcastReceiver() {
        broadcastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                checkSensorConnectivity()
            }
        }
        intentFilter = IntentFilter()
        intentFilter!!.addAction(Broadcast.CONNECTION_STATUS_CHANGED.name)
        LocalBroadcastManager.getInstance(this).registerReceiver(broadcastReceiver as BroadcastReceiver, intentFilter!!)
    }

    private fun checkSensorConnectivity() {
        if (SensorManager.getInstance().isConnected) {
            imgConnected.visibility = View.VISIBLE
        } else {
            imgConnected.visibility = View.INVISIBLE
        }
    }
}