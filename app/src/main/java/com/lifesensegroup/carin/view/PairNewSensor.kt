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
import androidx.fragment.app.DialogFragment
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
import com.lifesensegroup.carin.view.fragment.SensorActionPopup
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
    private var blinkingPopupFragment: SensorActionPopup? = null
    private var pairingPopupFragment: SensorActionPopup? = null
    private var shouldCompletePairing = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPairNewSensorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        BluetoothUtils.askToTurnOnBluetoothIfNeeded(this)

        comingFromQuestions = intent.getBooleanExtra(EXTRA_COMING_FROM_QUESTIONS, false)
        shouldConnectAfterClosing = intent.getBooleanExtra(EXTRA_SHOULD_CONNECT_AFTER_CLOSING, false)

        if (comingFromQuestions) {
            setFirstUseProperties()
        } else {
            setLaterTimeUseProperties()
        }

        sensorsRecyclerViewAdapter = SensorsRecyclerViewAdapter(this)
        binding.rvSensorsList.adapter = sensorsRecyclerViewAdapter
        binding.rvSensorsList.layoutManager = LinearLayoutManager(this)

        setBroadcastReceiver()

        binding.btnInfo.setOnClickListener { showConnectionGuide() }
        binding.btnPair.setOnClickListener { pairNewSensor() }
        binding.btnScan.setOnClickListener {
            disableConnectButton()
            shouldStartDiscovery()
        }

        hideScanningUI()
        disableConnectButton()
        shouldStartDiscovery()
    }

  //  private fun hideScanningUI() {
        fun hideScanningUI() {
        binding.tvScanning.visibility = View.INVISIBLE
        binding.scanningProgressCircle.visibility = View.INVISIBLE
        binding.btnScan.visibility = View.INVISIBLE
    }

   private fun setBroadcastReceiver() {
       // private fun setBroadcastReceiver() {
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
        broadcastReceiver?.let {
            LocalBroadcastManager.getInstance(this).registerReceiver(it, filter)
        }
    }

    private fun shouldStartDiscovery() {
   //     private fun shouldStartDiscovery() {
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        if (bluetoothAdapter == null) {
            Toast.makeText(this, R.string.bluetooth_not_supported, Toast.LENGTH_LONG).show()
            return
        }

        if (!bluetoothAdapter!!.isEnabled) {
            startActivityForResult(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE), RequestCode.ENABLE_BLUETOOTH.value)
        }

        if (!checkAndRequestBluetoothPermissions()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_ADMIN
                ),
                1
            )
        }
        return


        if (packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)) {
            SensorDiscoveryManager.getInstance(this).shouldStartDiscovery()
        } else {
            Toast.makeText(this, R.string.bluetooth_le_not_supported, Toast.LENGTH_LONG).show()
        }
    }

    private fun checkAndRequestBluetoothPermissions(): Boolean {
        val permissions = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED)
                permissions.add(Manifest.permission.BLUETOOTH_SCAN)
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED)
                permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
        }

        // For BLE scanning on older Android, check location
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED)
                permissions.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        return if (permissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, permissions.toTypedArray(), PERMISSION_REQUEST_CODE)
            false
        } else true
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                shouldStartDiscovery()
            } else {
                Toast.makeText(this, "Bluetooth permissions are required to scan devices", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showConnectionGuide() {
        val message = SensorVersion.values().find { it.name == ProfileManager.instance.get(ProfileInfo.StringType.SensorType) }?.let { sensorVersion ->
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
                sensorsRecyclerViewAdapter.getSensorsList().find { it.isSelected }?.let { sensor ->
                    SettingsManager.instance.set(Setting.StringType.SensorName, sensor.device.name)
                    SettingsManager.instance.set(Setting.StringType.SensorAddress, sensor.device.address)
                    SettingsManager.instance.set(Setting.IntType.SensorFirmwareVersion, 0)
                }
                LocalBroadcastManager.getInstance(this).sendBroadcast(Intent(Broadcast.PAIRING_FINISHED.name))
                closePairingPopup()
                finish()
            }
        }, 2000)
    }

    private fun showPairingPopup() {
        val dialog = SensorActionPopupFragment(SensorAction.PAIR, getString(R.string.pairing))
        pairingPopupFragment = dialog
        dialog.show(supportFragmentManager, SensorActionPopupFragment.PAIR_TAG)
    }

    private fun closePairingPopup() {
        pairingPopupFragment = null
        if (comingFromQuestions) {
            val intent = Intent(this, Home::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
        }
        if (shouldConnectAfterClosing && SettingsManager.instance.get(Setting.StringType.SensorName).isNotBlank()) {
            SensorManager.getInstance().startMeasure()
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
        broadcastReceiver?.let {
            LocalBroadcastManager.getInstance(this).unregisterReceiver(it)
        }
    }

    // SensorDiscovererDelegate methods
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

    // SensorBlinkerDelegate methods
    override fun connectingToSensor() {
        val dialog = SensorActionPopupFragment(SensorAction.BLINK, getString(R.string.connecting))
        blinkingPopupFragment = dialog
        dialog.show(supportFragmentManager, SensorActionPopupFragment.BLINK_TAG)
    }

    override fun blinkingStarted() {
        blinkingPopupFragment?.setText(getString(R.string.blinking))
    }

    override fun blinkingFinished() {
        dismissBlinkingPopup()
    }

    override fun blinkingAborted() {
        SensorBlinkingManager.getInstance(this).abortBlinking()
    }

    override fun connectionFailed() {
        dismissBlinkingPopup()
        Toast.makeText(this, "Connection failed", Toast.LENGTH_SHORT).show()
    }

    private fun dismissBlinkingPopup() {
        (blinkingPopupFragment as? androidx.fragment.app.DialogFragment)?.dismiss()
        blinkingPopupFragment = null
    }
}
