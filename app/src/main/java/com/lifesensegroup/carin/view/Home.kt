package com.lifesensegroup.carin.view

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.databinding.ActivityHomeBinding
import com.lifesensegroup.carin.enumeration.Broadcast
import com.lifesensegroup.carin.enumeration.MeasuringState
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.*
import com.lifesensegroup.carin.model.Appl
import com.lifesensegroup.carin.util.ObjectBoxManager
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.view.fragment.QualityOfLifeFragment
import android.util.Log
import android.text.Html
import androidx.core.view.isVisible

class Home : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private var connectionStatusBroadcastReceiver: BroadcastReceiver? = null
    private var syncStatusBroadcastReceiver: BroadcastReceiver? = null
    private var qualityOfLifeFragment: QualityOfLifeFragment? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Utils.askForAccessFineLocationPermission(this)
        NotificationsManager.getInstance().init(Appl.context())

        // Initialize ObjectBox
        ObjectBoxManager.init(this)

        setButtonsListeners()

        binding.fabStartMeasuring.setContent(resources.getString(R.string.start_measuring).uppercase())
        ResourcesCompat.getFont(this, R.font.futura_std_heavy)?.let { font ->
            binding.fabStartMeasuring.setTypeface(font)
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

        // Sync button visibility - match old logic
        if (CycleManager.instance.isMeasuring()) {
            binding.btnSync.visibility = View.INVISIBLE
        } else {
            binding.btnSync.visibility = View.VISIBLE
        }

        // FAB visibility - match old logic
        if (CycleManager.instance.isMeasuring() || SensorManager.getInstance().isConnected) {
            binding.fabStartMeasuring.visibility = View.GONE
        }
    }

    override fun onResume() {
        super.onResume()
        showQualityOfLifeDialogIfNeeded()

        // Sync button visibility - match old logic
        if (CycleManager.instance.isMeasuring()) {
            binding.btnSync.visibility = View.INVISIBLE
        } else {
            binding.btnSync.visibility = View.VISIBLE
        }
    }

    override fun onStop() {
        super.onStop()
        connectionStatusBroadcastReceiver?.let { LocalBroadcastManager.getInstance(this).unregisterReceiver(it) }
        syncStatusBroadcastReceiver?.let { LocalBroadcastManager.getInstance(this).unregisterReceiver(it) }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            setFABState()
            // EXACT COPY from old Realm:
            // FRA: I set the charts in a default state -> if it's your first time on the start screen there's no data to show
            if (!SettingsManager.instance.get(Setting.BooleanType.HasEverMeasured)) {
                setProgressChartDefault()
            } else {
                setProgress()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        ObjectBoxManager.close()
    }

    private fun showQualityOfLifeDialogIfNeeded() {
        qualityOfLifeFragment?.let { if (it.isVisible) return }

        val lastCycleNumber = SettingsManager.instance.get(Setting.IntType.LastCycleNumber)
        val startOfProgram = when {
            lastCycleNumber == 0 -> true
            lastCycleNumber >= 8 -> false
            else -> null
        }

        startOfProgram?.let { start ->
            if ((start && !SettingsManager.instance.get(Setting.BooleanType.DidShowQualityOfLifeDialogStart)) ||
                (!start && !SettingsManager.instance.get(Setting.BooleanType.DidShowQualityOfLifeDialogEnd))
            ) {
                qualityOfLifeFragment = QualityOfLifeFragment(start)
                qualityOfLifeFragment?.show(supportFragmentManager, "qualityOfLife")
            }
        }
    }

    private fun setSensorCycleStatus() {
        if (!CycleManager.instance.isMeasuring()) {
            CycleManager.instance.stopCycleForSensor()
        }
    }

    private fun setButtonsListeners() {
        binding.btnSync.setOnClickListener {
            if (!CycleManager.instance.isMeasuring()) {
                Utils.showStartSyncDialog(this@Home)
            }
        }
        binding.btnSync.background = null

        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.btnAddDrink.setOnClickListener {
            if (CycleManager.instance.isMeasuring()) {
                startActivity(Intent(this, AddDrink::class.java))
            } else {
                AlertDialog.Builder(this)
                    .setTitle(R.string.not_now)
                    .setMessage(R.string.log_drinks_while_measuring)
                    .setPositiveButton(R.string.got_it) { dialog, _ -> dialog.dismiss() }
                    .show()
                // If you have a .customized() extension, add it here
            }
        }

        binding.btnMeasure.setOnClickListener {
            startActivity(Intent(this, MeasureActivity::class.java))
        }

        binding.btnCalendar.setOnClickListener {
            startActivity(Intent(this, CycleCalendar::class.java))
        }

        binding.btnExercise.setOnClickListener {
            if (Utils.isConnectedToInternet(this)) {
                startActivity(Intent(this, ExercisesActivity::class.java))
            } else {
                Toast.makeText(this@Home, R.string.internet_connection_required, Toast.LENGTH_SHORT).show()
            }
        }

        binding.fabStartMeasuring.setOnClickListener {
            binding.btnSync.visibility = View.INVISIBLE
            Utils.showStartMeasuringDialog(this@Home)
        }
    }

    // EXACT COPY from old Realm setProgressChartDefault()
    private fun setProgressChartDefault() {
        binding.progressDonut.progress = 0
        binding.tvProgress.text = ""
    }

    // EXACT COPY from old Realm setProgressWillBeAvailableState()
    private fun showProgressNotAvailable() {
        binding.progressDonut.progress = 0

        // HTML formatting for superscript
        val htmlText = getString(R.string.progress_not_available)
        binding.tvProgress.text = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            Html.fromHtml(htmlText, Html.FROM_HTML_MODE_COMPACT)
        } else {
            Html.fromHtml(htmlText)
        }
    }

    // EXACT COPY from old Realm setProgress()
    private fun setProgress() {
        DBManager.instance.getLastCycle()?.let { cycle ->
            ProgressManager.instance.getProgressToShow()?.let { progress ->
                binding.progressDonut.progress = progress
                binding.tvProgress.text = String.format(getString(R.string.progress), progress)
            } ?: run {
                showProgressNotAvailable()
            }
        } ?: run {
            setProgressChartDefault()
        }
    }

    // EXACT COPY from old Realm setFABState()
    private fun setFABState() {
        when (CycleManager.instance.getMeasuringState()) {
            MeasuringState.ShouldMeasure -> {
                with(binding.fabStartMeasuring) {
                    visibility = View.VISIBLE
                    elevation = 2f
                    setBackgroundButtonColor(resources.getColor(R.color.persianGreen))
                    setOnClickListener { Utils.showStartMeasuringDialog(this@Home) }
                }
            }
            MeasuringState.ShouldNotMeasure -> {
                with(binding.fabStartMeasuring) {
                    visibility = View.VISIBLE
                    elevation = 0f
                    setBackgroundButtonColor(resources.getColor(R.color.grey226))
                    setOnClickListener { Utils.showShouldNotMeasureDialog(this@Home) }
                }
            }
            MeasuringState.Measuring -> binding.fabStartMeasuring.visibility = View.GONE
        }
    }

    // EXACT COPY from old Realm setConnectionStatusBroadcastReceiver()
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

    // EXACT COPY from old Realm setUISensorConnected()
    private fun setUISensorConnected() {
        if (SensorManager.getInstance().isConnected) {
            binding.imgConnected.visibility = View.VISIBLE
        } else {
            binding.imgConnected.visibility = View.INVISIBLE
        }
    }

    // EXACT COPY from old Realm setSyncStatusBroadcastReceiver()
    private fun setSyncStatusBroadcastReceiver() {
        syncStatusBroadcastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                var blink = true
                var txt = ""
                txt = intent?.getStringExtra("eventInfo").toString()

                if (txt == "looking for sensors")
                    txt = getString(R.string.looking_for_sensors)
                if (txt == "synchronizing_with_the_sensor")
                    txt = getString(R.string.synchronizing_with_the_sensor)
                if (txt == "lasttimesynced") {
                    blink = false
                    SettingsManager.instance.set(Setting.DateType.LastTimeDidSensorSync, java.util.Date())

                    // Old logic commented out - keeping exact copy
                    /*
                    txt = SettingsManager.instance.get(Setting.DateType.LastTimeDidSensorSync)?.let { date ->
                        Date().offsetFrom(date)?.let { dateComponent ->
                            String.format(resources.getString(R.string.last_time_synced), dateComponent.value, dateComponent.timeUnit)
                        }
                    } ?: resources.getString(R.string.never_linked)
                    */

                    // Temporary fix from old code
                    val date = java.util.Date()
                    txt = String.format(resources.getString(R.string.last_time_synced), 1, "sec")
                }
                setUISyncStatus(txt, blink)
            }
        }
        val intentFilter = IntentFilter()
        intentFilter.addAction(Broadcast.SYNCING_STATUS_CHANGED.name)
        LocalBroadcastManager.getInstance(this).registerReceiver(syncStatusBroadcastReceiver as BroadcastReceiver, intentFilter)
    }

    // EXACT COPY from old Realm setUISyncStatus()
    private fun setUISyncStatus(txt: String, blink: Boolean) {
        binding.tvSyncStatus.visibility = View.VISIBLE

        if (blink) {
            val blinkAnimation = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.blink)
            binding.tvSyncStatus.startAnimation(blinkAnimation)
        } else {
            binding.tvSyncStatus.clearAnimation()
        }

        binding.tvSyncStatus.text = txt
    }
}