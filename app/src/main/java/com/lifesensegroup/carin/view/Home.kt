package com.lifesensegroup.carin.view

import android.content.*
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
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
import org.jetbrains.anko.*
import java.util.*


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
        setUISyncStatus("")
        setSensorCycleStatus()

        if (!Testing.AVOID_SENDING_LOGS_TO_DB) {
            DataManager.instance.shouldSendLogsToDB(this)
        }

        if (CycleManager.instance.isMeasuring())
        {
            val layoutQM = findViewById<ImageButton>(R.id.btnSync)   // do not show sync button when measuring
            btnSync.visibility = View.INVISIBLE
        }
        else
        {
            val layoutQM = findViewById<ImageButton>(R.id.btnSync)   // enable sync button again
            btnSync.visibility = View.VISIBLE
        }
    }

    override fun onResume() {
        super.onResume()

        showQualityOfLifeDialogIfNeeded()
        if (CycleManager.instance.isMeasuring())
        {
            val layoutQM = findViewById<ImageButton>(R.id.btnSync)   // do not show sync button when measuring
            btnSync.visibility = View.INVISIBLE
        }
        else
        {
            val layoutQM = findViewById<ImageButton>(R.id.btnSync)   // enable sync button again
            btnSync.visibility = View.VISIBLE
        }
    }

    fun showQualityOfLifeDialogIfNeeded() {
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
                setProgress()
            }
        }
    }

    private fun setSensorCycleStatus() {
        if (!CycleManager.instance.isMeasuring()) {

            CycleManager.instance.stopCycleForSensor()
        }
    }

    private fun setButtonsListeners(){
        btnSync.setOnClickListener {
            if (!CycleManager.instance.isMeasuring())
            {
                Utils.showStartSyncDialog(this@Home)
            }
        }
        btnSync.background = null;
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
        btnMeasure.setOnClickListener {
            startActivity<MeasureActivity>()

        }
        btnCalendar.setOnClickListener { startActivity<CycleCalendar>() }
        btnExercise.setOnClickListener {
            if (Utils.isConnectedToInternet()){
                startActivity<ExercisesActivity>()
            } else {
                toast(R.string.internet_connection_required)
            }
        }
        fabStartMeasuring.setOnClickListener {
            btnSync.setVisibility(View.GONE);
            btnSync.visibility = View.INVISIBLE
           

            Utils.showStartMeasuringDialog(this@Home)
        //    val a = this.findViewById(appBar.id).getRootView()
         //   this.getWindow().getDecorView().findViewById(@+id/appBar)




        }
    }



    private fun setProgressChartDefault() {
        progressDonut.progress = 0
        tvProgress.text = ""
    }

    private fun setProgressWillBeAvailableState() {
        progressDonut.progress = 0
        tvProgress.text = getString(R.string.progress_not_available)
    }

    private fun setProgress() {
        DBManager.instance.getLastCycle()?.let {
            ProgressManager.instance.getProgressToShow()?.let { progress ->
                progressDonut.progress = progress
                tvProgress.text = String.format(getString(R.string.progress), progress)
            } ?: run {
                setProgressWillBeAvailableState()
            }
        } ?: run {
            setProgressChartDefault()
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
                var  txt = ""
                txt = intent?.getStringExtra("eventInfo").toString();



                setUISyncStatus(txt)
            }
        }
        val intentFilter = IntentFilter()
        intentFilter.addAction(Broadcast.SYNCING_STATUS_CHANGED.name)
        LocalBroadcastManager.getInstance(this).registerReceiver(syncStatusBroadcastReceiver as BroadcastReceiver, intentFilter)
    }

    private fun showReadoutEvent(evennr : Number)
    {
        tvSyncStatus.text = "Event readout : " + evennr.toString() + " of " + "XX"
        intent.putExtra("data", "Nothing to see here, move along.");
    }

    private fun setUISyncStatus(txt : String) {
        if (SensorManager.getInstance().isReadingOutEvent) {
             tvSyncStatus.visibility = View.VISIBLE
             val blinkAnimation = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.blink)
             tvSyncStatus.startAnimation(blinkAnimation)
             tvSyncStatus.text =  txt
        } else {
             tvSyncStatus.clearAnimation()
             tvSyncStatus.visibility = View.INVISIBLE
        }
    }
}