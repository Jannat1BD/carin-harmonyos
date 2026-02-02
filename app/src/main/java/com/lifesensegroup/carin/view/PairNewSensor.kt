package com.lifesensegroup.carin.view

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.SensorsRecyclerViewAdapter
import com.lifesensegroup.carin.databinding.ActivityPairNewSensorBinding
import com.lifesensegroup.carin.enumeration.*
import com.lifesensegroup.carin.interfaces.SensorBlinkerDelegate
import com.lifesensegroup.carin.interfaces.SensorDiscovererDelegate
import com.lifesensegroup.carin.manager.*
import com.lifesensegroup.carin.util.BluetoothUtils
import com.lifesensegroup.carin.util.customized
import com.lifesensegroup.carin.view.fragment.SensorActionPopupFragment

class PairNewSensor : AppCompatActivity(), SensorDiscovererDelegate, SensorBlinkerDelegate {

    companion object {
        const val EXTRA_COMING_FROM_QUESTIONS = "coming_from_questions"
        const val EXTRA_SHOULD_CONNECT_AFTER_CLOSING = "should_connect_after_closing"
        private const val PERMISSION_REQUEST_CODE = 1001
    }

    private lateinit var binding: ActivityPairNewSensorBinding
    private lateinit var sensorsRecyclerViewAdapter: SensorsRecyclerViewAdapter
    private var bluetoothAdapter: BluetoothAdapter? = null
    private var comingFromQuestions = false
    private var shouldConnectAfterClosing = false
    private val pairingHandler = Handler()
    private var broadcastReceiver: BroadcastReceiver? = null
    private var blinkingPopupFragment: SensorActionPopupFragment? = null
    private var pairingPopupFragment: SensorActionPopupFragment? = null
    private var shouldCompletePairing = true

    private val requiredPermissions: Array<String> by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.ACCESS_FINE_LOCATION // Still needed for older compatibility
            )
        } else {
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPairNewSensorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // FIX: Don't call BluetoothUtils.askToTurnOnBluetoothIfNeeded here
        // It might crash if permissions are not granted

        comingFromQuestions = intent.getBooleanExtra(EXTRA_COMING_FROM_QUESTIONS, false)
        shouldConnectAfterClosing = intent.getBooleanExtra(EXTRA_SHOULD_CONNECT_AFTER_CLOSING, false)

        if (comingFromQuestions) setFirstUseProperties() else setLaterTimeUseProperties()

        sensorsRecyclerViewAdapter = SensorsRecyclerViewAdapter(this)
        binding.rvSensorsList.adapter = sensorsRecyclerViewAdapter
        binding.rvSensorsList.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        setBroadcastReceiver()

        binding.btnInfo.setOnClickListener { showConnectionGuide() }
        binding.btnPair.setOnClickListener { pairNewSensor() }
        binding.btnScan.setOnClickListener {
            disableConnectButton()
            checkAndRequestBluetoothPermissions()
        }

        hideScanningUI()
        disableConnectButton()

        // FIX: Don't call shouldStartDiscovery() directly in onCreate
        // Check permissions first
        checkAndRequestBluetoothPermissionsBeforeStart()
    }

    private fun checkAndRequestBluetoothPermissionsBeforeStart() {
        val missing = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missing.isNotEmpty()) {
            // Request permissions first
            ActivityCompat.requestPermissions(this, missing.toTypedArray(), PERMISSION_REQUEST_CODE)
        } else {
            // Permissions granted, now check Bluetooth
            shouldStartDiscovery()
        }
    }

    private fun hideScanningUI() {
        binding.tvScanning.visibility = View.INVISIBLE
        binding.scanningProgressCircle.visibility = View.INVISIBLE
        binding.btnScan.visibility = View.INVISIBLE
    }

    private fun setBroadcastReceiver() {
        val filter = IntentFilter().apply {
            addAction(Broadcast.BLINKING_ABORTED.name)
            addAction(Broadcast.PAIRING_ABORTED.name)
        }
        broadcastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                intent?.action?.let { action ->
                    when (action) {
                        Broadcast.BLINKING_ABORTED.name -> blinkingAborted()
                        Broadcast.PAIRING_ABORTED.name -> shouldCompletePairing = false
                    }
                }
            }
        }
        broadcastReceiver?.let { LocalBroadcastManager.getInstance(this).registerReceiver(it, filter) }
    }

    private fun shouldStartDiscovery() {
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        if (bluetoothAdapter == null) {
            Toast.makeText(this, R.string.bluetooth_not_supported, Toast.LENGTH_LONG).show()
            return
        }

        if (!bluetoothAdapter!!.isEnabled) {
            // FIX: Check permissions before trying to enable Bluetooth
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (ActivityCompat.checkSelfPermission(
                        this,
                        Manifest.permission.BLUETOOTH_CONNECT
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    // Request permission first
                    ActivityCompat.requestPermissions(
                        this,
                        arrayOf(Manifest.permission.BLUETOOTH_CONNECT),
                        RequestCode.ENABLE_BLUETOOTH.value
                    )
                    return
                }
            }

            // FIX: Wrap in try-catch to prevent crash
            try {
                val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                startActivityForResult(enableBtIntent, RequestCode.ENABLE_BLUETOOTH.value)
            } catch (e: SecurityException) {
                // Handle permission error gracefully
                Toast.makeText(this,
                    "Please grant Bluetooth permission in app settings",
                    Toast.LENGTH_LONG).show()

                // Open app settings so user can grant permission
                val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                intent.data = android.net.Uri.parse("package:$packageName")
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this,
                    "Failed to open Bluetooth settings: ${e.message}",
                    Toast.LENGTH_SHORT).show()
            }
            return
        }

        if (packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)) {
            SensorDiscoveryManager.getInstance(this).stopDiscovery()
            SensorDiscoveryManager.getInstance(this).shouldStartDiscovery()
        } else {
            Toast.makeText(this, R.string.bluetooth_le_not_supported, Toast.LENGTH_LONG).show()
        }
    }

    private fun checkAndRequestBluetoothPermissions() {
        val missing = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toTypedArray(), PERMISSION_REQUEST_CODE)
        } else {
            shouldStartDiscovery()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                // Permissions granted, now try to start discovery
                shouldStartDiscovery()
            } else {
                Toast.makeText(this, "Bluetooth permissions are required to scan devices", Toast.LENGTH_SHORT).show()

                if (comingFromQuestions) {
                    val intent = Intent(this, Home::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                } else {
                    finish()
                }
            }
        } else if (requestCode == RequestCode.ENABLE_BLUETOOTH.value) {
            // Handle Bluetooth connect permission result
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, try to enable Bluetooth
                try {
                    val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                    startActivityForResult(enableBtIntent, RequestCode.ENABLE_BLUETOOTH.value)
                } catch (e: Exception) {
                    Toast.makeText(this, "Failed to enable Bluetooth", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Bluetooth permission required", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RequestCode.ENABLE_BLUETOOTH.value) {
            if (resultCode == Activity.RESULT_OK) {
                // Bluetooth enabled, start discovery
                if (packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)) {
                    SensorDiscoveryManager.getInstance(this).stopDiscovery()
                    SensorDiscoveryManager.getInstance(this).shouldStartDiscovery()
                }
            } else {
                Toast.makeText(this, "Bluetooth is required to pair sensors", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showConnectionGuide() {
        val message = SensorVersion.values()
            .find { it.name == ProfileManager.instance.get(ProfileInfo.StringType.SensorType) }
            ?.let { sensorVersion ->
                when (sensorVersion) {
                    SensorVersion.PRO -> getString(R.string.sensor_pairing_guide_sensor_v2_1)
                    SensorVersion.MINI, SensorVersion.TRAINING -> "No connection needed"
                }
            } ?: getString(R.string.sensor_pairing_guide_sensor_v2_1)

        AlertDialog.Builder(this)
            .setMessage(message)
            .setPositiveButton(R.string.got_it) { dialog, _ -> dialog.dismiss() }
            .show()
            .customized()
    }

    private fun pairNewSensor() {
        shouldCompletePairing = true
        SensorDiscoveryManager.getInstance(this).stopDiscovery()
        showPairingPopup()

        pairingHandler.postDelayed({
            if (shouldCompletePairing) {
                val selectedSensor = sensorsRecyclerViewAdapter.getSensorsList().find { it.isSelected }

                if (selectedSensor != null) {
                    SettingsManager.instance.set(Setting.StringType.SensorName, selectedSensor.device.name ?: "Unknown Sensor")
                    SettingsManager.instance.set(Setting.StringType.SensorAddress, selectedSensor.device.address ?: "")
                    SettingsManager.instance.set(Setting.IntType.SensorFirmwareVersion, 0)

                    LocalBroadcastManager.getInstance(this).sendBroadcast(Intent(Broadcast.PAIRING_FINISHED.name))

                    closePairingPopup()
                    finish()
                }
            }
        }, 2000)
    }

    private fun showPairingPopup() {
        val dialog = SensorActionPopupFragment(SensorAction.PAIR, getString(R.string.pairing))
        pairingPopupFragment = dialog
        dialog.show(supportFragmentManager, SensorActionPopupFragment.PAIR_TAG)
    }

    private fun closePairingPopup() {
        pairingPopupFragment?.let { if (it.isAdded) it.dismiss() }
        pairingPopupFragment = null

        if (comingFromQuestions) {
            val intent = Intent(this, Home::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
        }
        if (shouldConnectAfterClosing && SettingsManager.instance.get(Setting.StringType.SensorName).isNotBlank()) {
            // FIX: Use safe Bluetooth operation
            if (BluetoothUtils.isBluetoothEnabled(this)) {
                SensorManager.getInstance().startMeasure()
            } else {
                Toast.makeText(this, "Please enable Bluetooth to start measuring", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setFirstUseProperties() {
        binding.btnClose.text = getString(R.string.later)
        binding.btnClose.setOnClickListener {
            val intent = Intent(this, Home::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }
    }

    private fun setLaterTimeUseProperties() {
        binding.btnClose.text = getString(R.string.close)
        binding.btnClose.setOnClickListener { finish() }
    }

    fun enableConnectButton() {
        binding.btnPair.isEnabled = true
        binding.btnPair.alpha = 1f
    }

    private fun disableConnectButton() {
        binding.btnPair.isEnabled = false
        binding.btnPair.alpha = 0.24f
    }

    override fun onDestroy() {
        super.onDestroy()
        bluetoothAdapter?.cancelDiscovery()
        SensorDiscoveryManager.getInstance(this).stopAndKillDiscovery()
        SensorBlinkingManager.getInstance(this).kill()
        broadcastReceiver?.let { LocalBroadcastManager.getInstance(this).unregisterReceiver(it) }
    }

    // SensorDiscovererDelegate
    override fun setFoundSensors(sensors: Set<BluetoothDevice>) {
        sensorsRecyclerViewAdapter.setSensors(sensors)
    }

    override fun discoveryStarted() {
        binding.scanningProgressCircle.visibility = View.VISIBLE
        binding.tvScanning.visibility = View.VISIBLE
        binding.btnScan.visibility = View.GONE
    }

    override fun discoveryFinished() {
        binding.scanningProgressCircle.visibility = View.GONE
        binding.tvScanning.visibility = View.GONE
        binding.btnScan.visibility = View.VISIBLE
    }

    // SensorBlinkerDelegate
    override fun connectingToSensor() {
        val dialog = SensorActionPopupFragment(SensorAction.BLINK, getString(R.string.connecting))
        blinkingPopupFragment = dialog
        dialog.show(supportFragmentManager, SensorActionPopupFragment.BLINK_TAG)
    }

    override fun blinkingStarted() {
        blinkingPopupFragment?.setText(getString(R.string.blinking))
    }

    override fun blinkingFinished() {
        blinkingPopupFragment?.let { if (it.isAdded) it.dismiss() }
        blinkingPopupFragment = null
    }

    override fun blinkingAborted() {
        SensorBlinkingManager.getInstance(this).abortBlinking()
    }

    override fun connectionFailed() {
        blinkingPopupFragment?.let { if (it.isAdded) it.dismiss() }
        blinkingPopupFragment = null
        Toast.makeText(this, "Connection failed", Toast.LENGTH_SHORT).show()
    }
}