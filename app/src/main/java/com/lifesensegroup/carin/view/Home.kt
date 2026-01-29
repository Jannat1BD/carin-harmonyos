package com.lifesensegroup.carin.view

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.View
import android.widget.Toast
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
import com.lifesensegroup.carin.model.Drink
import com.lifesensegroup.carin.util.ObjectBoxManager
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.view.fragment.QualityOfLifeFragment
import android.util.Log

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

        // Check if already measuring when app starts
        if (CycleManager.instance.isMeasuring()) {
            binding.fabStartMeasuring.visibility = View.GONE
        }
        binding.btnSync.visibility = View.GONE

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

        // Check and auto-reconnect if needed
        checkAndReconnectSensorIfNeeded()

        setUISyncStatus("", false)
        setSensorCycleStatus()

        if (CycleManager.instance.isMeasuring() || SensorManager.getInstance().isConnected) {
            binding.fabStartMeasuring.visibility = View.GONE
        }

        binding.btnSync.visibility = View.GONE
    }

    override fun onResume() {
        super.onResume()
        showQualityOfLifeDialogIfNeeded()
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

            // Check if user has ever measured
            if (!SettingsManager.instance.get(Setting.BooleanType.HasEverMeasured)) {
                // First time user - show default
                setProgressChartDefault()
            } else {
                loadLastCycleProgress()
            }
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        ObjectBoxManager.close() // safely close ObjectBox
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

    private fun checkAndReconnectSensorIfNeeded() {
        if (CycleManager.instance.isMeasuring()) {
            // Check if we have a sensor name saved (sensor was previously paired)
            val sensorName = SettingsManager.instance.get(Setting.StringType.SensorName)
            if (sensorName.isNotEmpty() && !SensorManager.getInstance().isConnected) {
                // Auto-reconnect to sensor when measurement is active
                SensorManager.getInstance().setSensorCommunication(false)
            }
        }
    }

    private fun setButtonsListeners() {
        binding.btnSync.setOnClickListener {
            if (!CycleManager.instance.isMeasuring()) {
                Utils.showStartSyncDialog(this@Home)
            }
        }
        binding.btnSync.background = null

        binding.btnSettings.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }
       // binding.btnTutorial.setOnClickListener { startActivity(Intent(this, VideoTutorials::class.java)) }

        binding.btnAddDrink.setOnClickListener {
            if (CycleManager.instance.isMeasuring()) {
                startActivity(Intent(this, AddDrink::class.java))
            } else {
                // This should use Utils.customized() method
                androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle(R.string.not_now)
                    .setMessage(R.string.log_drinks_while_measuring)
                    .setPositiveButton(R.string.got_it) { dialog, _ -> dialog.dismiss() }
                    .show()
                    .let { dialog ->
                        // Apply custom styling if you have a customized() extension
                        // dialog.customized()
                    }
            }
        }

        binding.btnMeasure.setOnClickListener { startActivity(Intent(this, MeasureActivity::class.java)) }
        binding.btnCalendar.setOnClickListener { startActivity(Intent(this, CycleCalendar::class.java)) }
        binding.btnExercise.setOnClickListener {
            if (Utils.isConnectedToInternet(this)) {
                startActivity(Intent(this, ExercisesActivity::class.java))
            } else {
                Toast.makeText(this@Home, R.string.internet_connection_required, Toast.LENGTH_SHORT).show()
            }
        }

        // Remove the old fab click listener since we're handling it in setFABState()
    }

    private fun setProgressChartDefault() {
        binding.progressDonut.progress = 0
        binding.tvProgress.text = ""
    }

    private fun loadLastCycleProgress() {
        // Get the last cycle
        val lastCycle = CycleManager.instance.getLastCycle()

        if (lastCycle == null) {
            // No cycles yet
            showProgressNotAvailable()
            return
        }

        // Check if it's cycle 1
        if (lastCycle.number == 1L) {
            // For cycle 1, show "progress not available" message
            showProgressNotAvailable()
            return
        }

        // For cycle 2+, calculate and show progress
        val progress = ProgressManager.instance.getProgressToShow()
        if (progress == null) {
            showProgressNotAvailable()
        } else {
            updateProgressUI(progress)
        }
    }


    private fun showProgressNotAvailable() {
        runOnUiThread {
            binding.progressDonut.progress = 0
            binding.tvProgress.text = getString(R.string.progress_not_available)
            // Make text smaller if needed
            binding.tvProgress.textSize = 14f
        }
    }

    private fun updateProgressUI(progress: Int) {
        runOnUiThread {
            binding.progressDonut.progress = progress
            binding.tvProgress.text = String.format(getString(R.string.progress), progress)
            // Reset to normal size
            binding.tvProgress.textSize = resources.getDimension(R.dimen.progressFontSize)
        }
    }


    private fun setUISyncStatus(txt: String, blink: Boolean) {
        binding.tvSyncStatus.visibility = View.VISIBLE
        if (blink) {
            binding.tvSyncStatus.startAnimation(android.view.animation.AnimationUtils.loadAnimation(this, R.anim.blink))
        } else {
            binding.tvSyncStatus.clearAnimation()
        }
        binding.tvSyncStatus.text = txt
    }

    private fun setFABState() {
        when (CycleManager.instance.getMeasuringState()) {
            MeasuringState.ShouldMeasure -> {
                binding.fabStartMeasuring.apply {
                    visibility = View.VISIBLE
                    elevation = 2f
                    setBackgroundButtonColor(resources.getColor(R.color.persianGreen))
                    setOnClickListener {
                        // Green button: Show start measuring dialog
                        Utils.showStartMeasuringDialog(this@Home)
                    }
                }
            }
            MeasuringState.ShouldNotMeasure -> {
                binding.fabStartMeasuring.apply {
                    visibility = View.VISIBLE
                    elevation = 0f
                    setBackgroundButtonColor(resources.getColor(R.color.grey226))
                    setOnClickListener {
                        // Grey button: Show "should not measure" dialog with "Start Anyway" option
                        Utils.showShouldNotMeasureDialog(this@Home)
                    }
                }
            }
            MeasuringState.Measuring -> {
                binding.fabStartMeasuring.visibility = View.GONE
            }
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
        val isConnected = SensorManager.getInstance().isConnected
        Log.d("HOME_DEBUG", "Sensor connected: $isConnected")
        binding.imgConnected.visibility = if (isConnected) View.VISIBLE else View.INVISIBLE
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

    object InMemoryStore {
        var currentCycleProgress: Int? = null
        var hasEverMeasured: Boolean = false
        var currentCycleNumber: Int? = null
    }
}