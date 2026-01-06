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
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.model.Drink
import com.lifesensegroup.carin.util.ObjectBoxManager
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.customized
import com.lifesensegroup.carin.view.fragment.QualityOfLifeFragment
import java.util.Date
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
            if (!SettingsManager.instance.get(Setting.BooleanType.HasEverMeasured)) {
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
        binding.btnTutorial.setOnClickListener { startActivity(Intent(this, VideoTutorials::class.java)) }

        binding.btnAddDrink.setOnClickListener {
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

        binding.btnMeasure.setOnClickListener { startActivity(Intent(this, MeasureActivity::class.java)) }
        binding.btnCalendar.setOnClickListener { startActivity(Intent(this, CycleCalendar::class.java)) }
        binding.btnExercise.setOnClickListener {
            if (Utils.isConnectedToInternet(this)) {
                startActivity(Intent(this, ExercisesActivity::class.java))
            } else {
                Toast.makeText(this@Home, R.string.internet_connection_required, Toast.LENGTH_SHORT).show()
            }
        }

        binding.fabStartMeasuring.setOnClickListener {
            binding.fabStartMeasuring.visibility = View.GONE

            val dialog = AlertDialog.Builder(this@Home)
                .setTitle(R.string.start_measuring)
                .setMessage(R.string.start_measuring_details)
                .setPositiveButton(R.string.start) { _, _ ->
                    // Start syncing and measuring ONLY if user clicks Start
                    SensorManager.getInstance().startSync()

                    // Use CycleManager to create the new cycle (it handles automatic numbering)
                    val newCycle = CycleManager.instance.createNewCycle()

                    // Update settings
                    SettingsManager.instance.set(Setting.BooleanType.HasEverMeasured, true)
                    SettingsManager.instance.set(
                        Setting.IntType.LastCycleNumber,
                        (newCycle.number ?: 1L).toInt()
                    )

                    // Hide the button immediately
                    binding.fabStartMeasuring.visibility = View.GONE

                    Log.d("Home", "Created new cycle ${newCycle.number} with start date: ${newCycle.startDate}")
                }
                .setNegativeButton(R.string.cancel) { dialog, _ ->
                    dialog.dismiss()
                    binding.fabStartMeasuring.visibility = View.VISIBLE
                }
                .show()

            dialog.customized()
        }
    }

    private fun setProgressChartDefault() {
        binding.progressDonut.progress = 0
        binding.tvProgress.text = ""
    }

    private fun loadLastCycleProgress() {
        // Get the last cycle from CycleManager
        val cycle = CycleManager.instance.getLastCycle() ?: return

        // Get drinks for this cycle
        val drinks = cycle.number?.let { cycleNumber ->
            ObjectBoxManager.getDrinksForCycle(cycleNumber)
        } ?: emptyList()

        // Calculate progress
        val progress = drinks.sumOf { it.quantity ?: 0L }.toInt()
        binding.progressDonut.progress = progress
        binding.tvProgress.text = getString(R.string.progress, progress)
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
                        // Show the start measuring dialog
                        showStartMeasuringDialog()
                    }
                }
            }
            MeasuringState.ShouldNotMeasure -> {
                binding.fabStartMeasuring.apply {
                    visibility = View.VISIBLE
                    elevation = 0f
                    setBackgroundButtonColor(resources.getColor(R.color.grey226))
                    setOnClickListener {
                        Utils.showShouldNotMeasureDialog(this@Home)
                    }
                }
            }
            MeasuringState.Measuring -> {
                binding.fabStartMeasuring.visibility = View.GONE
            }
        }
    }

    private fun showStartMeasuringDialog() {
        binding.fabStartMeasuring.visibility = View.GONE

        val dialog = AlertDialog.Builder(this@Home)
            .setTitle(R.string.start_measuring)
            .setMessage(R.string.start_measuring_details)
            .setPositiveButton(R.string.start) { _, _ ->
                try {
                    Log.d("Home", "Starting measurement process...")

                    SensorManager.getInstance().startSync()
                    Log.d("Home", "Sensor sync started")

                    val newCycle = CycleManager.instance.createNewCycle()
                    Log.d("Home", "New cycle created: number=${newCycle.number}")

                    SettingsManager.instance.set(Setting.BooleanType.HasEverMeasured, true)
                    val cycleNumber = (newCycle.number ?: 1L).toInt()
                    SettingsManager.instance.set(Setting.IntType.LastCycleNumber, cycleNumber)
                    Log.d("Home", "Settings updated: cycleNumber=$cycleNumber")

                    binding.fabStartMeasuring.visibility = View.GONE

                    Log.d("Home", "Measurement started successfully")

                } catch (e: Exception) {
                    Log.e("Home", "Error in measurement start: ${e.message}", e)
                    e.printStackTrace()
                    Toast.makeText(
                        this@Home,
                        "Error starting measurement: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                    binding.fabStartMeasuring.visibility = View.VISIBLE
                }
            }
            .setNegativeButton(R.string.cancel) { dialog, _ ->
                dialog.dismiss()
                binding.fabStartMeasuring.visibility = View.VISIBLE
            }
            .show()

        dialog.customized()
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