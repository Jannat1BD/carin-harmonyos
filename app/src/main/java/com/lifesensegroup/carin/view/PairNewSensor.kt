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
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import android.view.View
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.SensorsRecyclerViewAdapter
import com.lifesensegroup.carin.enumeration.*
import com.lifesensegroup.carin.interfaces.SensorBlinkerDelegate
import com.lifesensegroup.carin.interfaces.SensorDiscovererDelegate
import com.lifesensegroup.carin.manager.*
import com.lifesensegroup.carin.util.BluetoothUtils
import com.lifesensegroup.carin.util.customized
import com.lifesensegroup.carin.view.fragment.SensorActionPopup
import com.lifesensegroup.carin.view.fragment.SensorActionPopupFragment
import kotlinx.android.synthetic.main.activity_pair_new_sensor.*

class PairNewSensor : AppCompatActivity(), SensorDiscovererDelegate, SensorBlinkerDelegate {

    companion object {
        const val EXTRA_COMING_FROM_QUESTIONS = "coming_from_questions"
        const val EXTRA_SHOULD_CONNECT_AFTER_CLOSING = "should_connect_after_closing"
    }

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
        setContentView(R.layout.activity_pair_new_sensor)

        BluetoothUtils.askToTurnOnBluetoothIfNeeded(this)

        comingFromQuestions = intent.getBooleanExtra(EXTRA_COMING_FROM_QUESTIONS, false)
        shouldConnectAfterClosing = intent.getBooleanExtra(EXTRA_SHOULD_CONNECT_AFTER_CLOSING, false)

        if (comingFromQuestions) {
            setFirstUseProperties()
        } else {
            setLaterTimeUseProperties()
        }

        sensorsRecyclerViewAdapter = SensorsRecyclerViewAdapter(this)
        rvSensorsList.adapter = sensorsRecyclerViewAdapter
        rvSensorsList.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)

        setBroadcastReceiver()
        hideScanningUI()
        //disableConnectButton()
        shouldStartDiscovery()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == RequestCode.REQUEST_FINE_LOCATION_PERMISSIONS.value) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                shouldStartDiscovery()
            } else {
                val intent = Intent(this, Home::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                startActivity(intent)
            }
        }
    }

    private fun setBroadcastReceiver() {
        val filter = IntentFilter().also {
            it.addAction(Broadcast.BLINKING_ABORTED.name)
            it.addAction(Broadcast.PAIRING_ABORTED.name)
        }
        broadcastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    Broadcast.BLINKING_ABORTED.name -> blinkingAborted()
                    Broadcast.PAIRING_ABORTED.name -> shouldCompletePairing = false
                }
            }
        }
        broadcastReceiver?.let {
            LocalBroadcastManager.getInstance(this).registerReceiver(it, filter)
        }
    }

    private fun shouldStartDiscovery() {
        BluetoothAdapter.getDefaultAdapter()?.let {
            if (packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE) && it.isEnabled) {
                SensorDiscoveryManager.getInstance(this).shouldStartDiscovery()
            } else {
                val intent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                startActivityForResult(intent, RequestCode.ENABLE_BLUETOOTH.value)
            }
        } ?: Toast.makeText(this, R.string.bluetooth_not_supported, Toast.LENGTH_LONG).show()
    }

    private fun hideScanningUI() {
        tvScanning.visibility = View.INVISIBLE
        scanningProgressCircle.visibility = View.INVISIBLE
        btnScan.visibility = View.INVISIBLE
    }

    private fun closePairingPopup() {
        pairingPopupFragment = null
        val intent = Intent(this, Home::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
    }

    private fun setFirstUseProperties() {
        btnClose.text = resources.getString(R.string.later)
        btnClose.setOnClickListener {
            val intent = Intent(this, Home::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }
    }

    private fun setLaterTimeUseProperties() {
        btnClose.text = resources.getString(R.string.close)
        btnClose.setOnClickListener { finish() }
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

    override fun setFoundSensors(sensors: Set<BluetoothDevice>) {
        sensorsRecyclerViewAdapter.setSensors(sensors)
    }

    override fun discoveryStarted() {
        scanningProgressCircle.visibility = View.VISIBLE
        tvScanning.visibility = View.VISIBLE
        btnScan.visibility = View.GONE
    }

    override fun discoveryFinished() {
        scanningProgressCircle.visibility = View.GONE
        tvScanning.visibility = View.GONE
        btnScan.visibility = View.VISIBLE
    }

    // Implementing the missing methods from SensorBlinkerDelegate

    override fun connectingToSensor() {
        // Your logic for connecting to the sensor
        Toast.makeText(this, "Connecting to sensor...", Toast.LENGTH_SHORT).show()
    }

    override fun blinkingStarted() {
// Your l

        Toast.makeText(this, "Blinking started!", Toast.LENGTH_SHORT).show()
    }

    override fun blinkingFinished() {
// Your l

        Toast.makeText(this, "Blinking finished!", Toast.LENGTH_SHORT).show()
    }
    override fun blinkingAborted() {
// Your l

        Toast.makeText(this, "Blinking aborted!", Toast.LENGTH_SHORT).show()
    }
    override fun connectionFailed() {
// Your l

        Toast.makeText(this, "Blinking failed!", Toast.LENGTH_SHORT).show()
    }

}
