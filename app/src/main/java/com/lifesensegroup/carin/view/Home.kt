package com.lifesensegroup.carin.view

import android.content.*
import android.os.Bundle
import android.os.Handler
import android.support.v4.content.LocalBroadcastManager
import android.support.v7.app.AlertDialog
import android.support.v7.app.AppCompatActivity
import android.view.View
import android.widget.Toast
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.*
import com.lifesensegroup.carin.util.Utils
import kotlinx.android.synthetic.main.activity_home.*
import java.util.*
import android.content.Intent
import com.crashlytics.android.Crashlytics
import com.lifesensegroup.carin.enumeration.Broadcast
import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.Setting
import io.fabric.sdk.android.Fabric


/**
 * Created by Asmita_Tecocraft on 8/18/2018.
 */
class Home : AppCompatActivity(), View.OnClickListener {


    private val TAG = "Home1"
    /**
     * PROGRESS DEMO MODE that animates the progress at the start of the Home1 screen
     */
    private val PROGRESS_DEMO = false

    /**
     * VIDEO DEMO MODE that allows you to go to video section even if you haven't the sensor
     */
    private val VIDEO_DEMO = false

    /**
     * FAB UNLOCKED to freely create cycles without waiting for their end
     */
    private val FAB_UNLOCKED = false

    var broadcastReceiver: BroadcastReceiver? = null
    var intentFilter: IntentFilter? = null

    var duration1: Long? = null
    var duration2_3: Long? = null
    lateinit var fibres: String
    var isLeaked: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        init()
    }

    private fun init() {
        Utils.askForAccessCoarseLocationPermission(this)
        if (!SensorManager.getInstance().bluetoothManagerIsInitialized()) {
            SensorManager.getInstance().init(applicationContext)
        }

        NotificationsManager.getInstance().init(applicationContext)

        if (SettingsManager.instance.get(Setting.BooleanType.IsBuildingLeak)) {
            SettingsManager.instance.decreaseExpectedEvent()
            SettingsManager.instance.set(Setting.BooleanType.IsBuildingLeak, false)
        }

        if (!SettingsManager.instance.get(Setting.BooleanType.HasDoneFirstConfiguration)) {
            showDoFirstConfigurationAlert()
        }

        btnSettings.setOnClickListener(this)
        btnTutorial.setOnClickListener(this)
        btnAddDrink.setOnClickListener(this)
        btnExercise.setOnClickListener(this)
        fabStartMeasure.setOnClickListener(this)
        btnCalendar.setOnClickListener(this)
        btnMeasure.setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btnSettings -> {
                val i = Intent(this@Home, Settings::class.java)
                startActivity(i)
            }
            R.id.btnTutorial -> {
                val i = Intent(this@Home, VideoTutorials::class.java)
                startActivity(i)

            }
            R.id.btnAddDrink -> {
                if (CycleManager.instance.isMeasuring()) {
                    val i = Intent(this@Home, AddDrink::class.java)
                    startActivity(i)
                } else {
                    val dialog = AlertDialog.Builder(this@Home).create()
                    dialog.setTitle(resources.getText(R.string.not_yet))
                    dialog.setMessage(resources.getText(R.string.log_drinks_while_measuring))
                    dialog.setButton(DialogInterface.BUTTON_POSITIVE, resources.getText(R.string.got_it)) { dialog, which -> dialog.dismiss() }
                    dialog.show()
                }
            }
            R.id.btnMeasure -> {
                val i = Intent(this@Home, Measure::class.java)
                startActivity(i)
            }
            R.id.btnExercise->{
                checkIsMeasuringDayFinished()
            }
            R.id.fabStartMeasure->{
                val dialog = AlertDialog.Builder(this).create()
                dialog.setMessage(resources.getText(R.string.start_measuring))
                dialog.setButton(DialogInterface.BUTTON_POSITIVE, resources.getText(R.string.start)) { dialog, which -> startMeasure() }
                dialog.setButton(DialogInterface.BUTTON_NEGATIVE, resources.getText(R.string.cancel)) { dialog, which -> dialog.dismiss() }
                dialog.setCancelable(false)
                dialog.show()
            }
            R.id.btnCalendar->{
                val i = Intent(this, CycleCalendar::class.java)
                startActivity(i)
            }
        }
    }

    private fun showDoFirstConfigurationAlert() {
        val dialog = AlertDialog.Builder(this).create()
        dialog.setTitle(R.string.do_first_configuration_title)
        dialog.setMessage(getText(R.string.do_first_configuration_message))
        dialog.setButton(DialogInterface.BUTTON_POSITIVE, getText(R.string.got_it)) { dialog, which ->
            val i = Intent(this@Home, IntroActivity::class.java)
            finish()
            startActivity(i)
        }
        dialog.show()
    }


    // FRA: Floating Action Button made visible or not depending on the state of the current cycle (if a cycle is running, you can't start a new one)
    // FRA: Note: You must set the whole fabLayout visibility, if you set just the fab visibility some problems occur
    private fun setFabVisibility() {
        /////
        if (FAB_UNLOCKED) {
            fabStartMeasure.show()
            return
        }
        /////

        if (SettingsManager.instance.get(Setting.IntType.LastCycleNumber) != 0) {
            if (CycleManager.instance.isMeasuring()) {
                fabStartMeasure.hide()
            } else {
                fabStartMeasure.show()
            }
        } else {
            fabStartMeasure.show()
        }
    }

    private fun setProgressChartDefault() {
        progressDonut.progress = 0
    }

    private fun setButtonsDisabled() {
        btnMeasure.isEnabled = false
        btnCalendar.isEnabled = false
        btnExercise.isEnabled = false
        btnAddDrink.isEnabled = false
    }

    // Setting the value of the charts. Dimensions, colors and animationMode are set in the xml.
    // PS: Animation mode doesn't change anything in this case, I think it changes the filling mode when you have an array of values, not just one
    private fun setProgressChart() {
        /////
        if (PROGRESS_DEMO) {
            setAnimatedProgress(0, 100)
            return
        }
        /////

        val lastFinishedCycle = DBManager.instance.getLastFinishedCycle()

        if (lastFinishedCycle != null && lastFinishedCycle.number!! >= 2) {
            val lastFinishedCycleProgress = lastFinishedCycle.progress
            tvProgressInfoPercentage.text=lastFinishedCycleProgress.toString() + "%"
            if (lastFinishedCycleProgress != 0) {
                progressDonut.progress = lastFinishedCycleProgress
            } else {
                progressDonut.progress = 1
            }
        } else {
            tvProgressInfoPercentage.visibility = View.INVISIBLE
            tvProgressString.text = getString(R.string.progress_not_available)
            progressDonut.progress = 1
        }
    }

    fun setButtonsEnabled() {
        btnMeasure.isEnabled = true
        btnCalendar.isEnabled = true
        btnExercise.isEnabled = true
        btnAddDrink.isEnabled = true
    }



    private fun checkIsMeasuringDayFinished() {
        val lastFinishedCycle = DBManager.instance.getLastFinishedCycle() //get the last finished cycle number
        if (lastFinishedCycle != null) {
            if (lastFinishedCycle.isFinished) { //is cycle finished
                if (!(SettingsManager.instance.get(Setting.StringType.SensorName) == "" || VIDEO_DEMO)) {
                    val finishedCycleNum = lastFinishedCycle.number!! //finished cycle number
                    if (finishedCycleNum != 7 && ProfileManager.instance.get(ProfileInfo.IntType.Weight) < 100) { //at the end of last finished cycle weight is <100
                        if (!lastFinishedCycle.getLeaks().isEmpty()) { //leaks detected
                            isLeaked = true
                            val leakList = lastFinishedCycle.getLeaks()
                            for (leak in leakList) {
                                if (leak.activity!! >= 0 && leak.activity!! <= 2) { //Activity 1
                                    duration1 = duration1!! + DBManager.getWetTimeFor(leak)
                                } else {//Activity 2_3
                                    duration2_3 = duration1!! + DBManager.getWetTimeFor(leak)
                                }
                            }
                            if (duration1!! < duration2_3!!) { //fast fibres
                                fibres = "Fast"
                            }
                            if (duration1!! > duration2_3!!) { //slow fibres
                                fibres = "Slow"
                            } else { //both fibres
                                fibres = "Both"
                            }
                        } else { //no leaks detected
                            isLeaked = false
                        }
                        val i = Intent(this@Home, Exercise::class.java)
                        i.putExtra("measuring_day", finishedCycleNum)
                        i.putExtra("fibres_type", fibres)
                        i.putExtra("is_leak_detected", isLeaked)
                        startActivity(i)
                    } else {
                        Toast.makeText(this@Home, getString(R.string.weight_more_than_hundred), Toast.LENGTH_LONG).show()
                    }
                } else {
                    Toast.makeText(this@Home, getString(R.string.linkSensor), Toast.LENGTH_LONG).show()
                }
            }
        } else {
            val i = Intent(this@Home, Exercise::class.java)
            i.putExtra("is_leak_detected", false)
            i.putExtra("measuring_day", 0)
            startActivity(i)
        }
    }

    fun startMeasure() {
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
            setButtonsEnabled()
            mask.visibility=View.INVISIBLE
        }

        fabStartMeasure.hide()

        setProgressChart()

        SensorManager.getInstance().setSensorCommunication(this)
    }



    // FRA: For demo mode
    private fun setAnimatedProgress(startProgress: Int, endProgress: Int) {
        progressDonut.progress = startProgress
        tvProgressInfoPercentage.text = startProgress.toString() + "%"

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
                    tvProgressInfoPercentage.text = newStep.toString() + "%"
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



    override fun onPause() {
        super.onPause()

        broadcastReceiver?.let { LocalBroadcastManager.getInstance(this).unregisterReceiver(it) }
    }

    override fun onStart() {
        super.onStart()
        // TODO disable when not testing Database! (to avoid fake logs)
        DataManager.instance.shouldSendLogsToDB()
    }

    override fun onResume() {
        super.onResume()
        setConnectionStatusBroadcastReceiver()
        checkSensorConnectivity()
        CycleManager.instance.finishCyclesIfNeeded() //if cycle has done then finish that cycle

        // FRA: I set the charts in a default state -> if it's your first time on the start screen there's no data to show
        if (!SettingsManager.instance.get(Setting.BooleanType.HasEverMeasured)) {
            setProgressChartDefault()
            setButtonsDisabled()
            mask.visibility = View.VISIBLE
            mask.isEnabled = true
        } else {
            setProgressChart()
        }
        setFabVisibility()

        SensorManager.getInstance().setSensorCommunication(this)
    }
}