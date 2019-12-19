package com.lifesensegroup.carin.view

import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.SensorsRecyclerViewAdapter
import com.lifesensegroup.carin.enumeration.*
import com.lifesensegroup.carin.interfaces.SensorBlinkerDelegate
import com.lifesensegroup.carin.interfaces.SensorDiscovererDelegate
import com.lifesensegroup.carin.interfaces.SensorPairerDelegate
import com.lifesensegroup.carin.manager.*
import com.lifesensegroup.carin.util.customized
import kotlinx.android.synthetic.main.activity_pair_new_sensor.*
import org.jetbrains.anko.*
import org.jetbrains.anko.sdk25.coroutines.onClick
import java.util.*

class PairNewSensor : AppCompatActivity(), SensorPairerDelegate, SensorDiscovererDelegate, SensorBlinkerDelegate {

    companion object {
        const val EXTRA_COMING_FROM_QUESTIONS = "coming_from_questions"
        const val EXTRA_SHOULD_CONNECT_AFTER_CLOSING = "should_connect_after_closing"
    }

    private lateinit var sensorsRecyclerViewAdapter: SensorsRecyclerViewAdapter
    private var sensorActionPopup: SensorActionPopup? = null
    private val POPUP_REQUEST_CODE = 1

    private lateinit var sensorManager: SensorManager
    private var bluetoothAdapter: BluetoothAdapter? = null

    private var comingFromQuestions = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pair_new_sensor)

        comingFromQuestions = intent.getBooleanExtra(EXTRA_COMING_FROM_QUESTIONS, false)

        if (comingFromQuestions) {
            setFirstUseProperties()
        } else {
            setLaterTimeUseProperties()
        }

        sensorsRecyclerViewAdapter = SensorsRecyclerViewAdapter(this)
        //sensorManager = SensorManager.getInstance()

        rvSensorsList.adapter = sensorsRecyclerViewAdapter
        rvSensorsList.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        //sensorManager.sensorActionDelegate = this


        btnInfo.onClick { showConnectionGuide() }
        btnPair.onClick { saveNewSensorInfo() }
        btnScan.onClick {
            disableConnectButton()
            shouldStartDiscovery()

        }

        hideScanningUI()
        disableConnectButton()
        shouldStartDiscovery()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == RequestCode.REQUEST_FINE_LOCATION_PERMISSIONS.value) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                shouldStartDiscovery()
            } else {
                if (comingFromQuestions) {
                    startActivity(intentFor<Home>().clearTop())
                } else {
                    finish()
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            RequestCode.ENABLE_BLUETOOTH.value -> {
                if (resultCode == Activity.RESULT_OK) {
                    shouldStartDiscovery()
                }
            }
        }
    }

    private fun shouldStartDiscovery() {
        BluetoothAdapter.getDefaultAdapter()?.let {
            if (packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)) {
                if (it.isEnabled) {
                    SensorDiscoveryManager.getInstance(this).shouldStartDiscovery()
                } else {
                    startActivityForResult(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE), RequestCode.ENABLE_BLUETOOTH.value)
                }
            } else {
                Toast.makeText(this, R.string.bluetooth_le_not_supported, Toast.LENGTH_LONG).show()
            }
        } ?: Toast.makeText(this, R.string.bluetooth_not_supported, Toast.LENGTH_LONG).show()
    }

    private fun hideScanningUI() {
        tvScanning.visibility = View.INVISIBLE
        scanningProgressCircle.visibility = View.INVISIBLE
        btnScan.visibility = View.INVISIBLE
    }

    private fun showConnectionGuide() {
        val message = SensorVersion.values().find { it.name == ProfileManager.instance.get(ProfileInfo.StringType.SensorType) }?.let { sensorVersion ->
            when (sensorVersion) {
                SensorVersion.V2_0 -> resources.getString(R.string.sensor_pairing_guide_sensor_v2_0)
                SensorVersion.V2_1 -> resources.getString(R.string.sensor_pairing_guide_sensor_v2_1)
            }
        } ?: resources.getString(R.string.sensor_pairing_guide_sensor_v2_1)

        AlertDialog.Builder(this)
                .setMessage(message)
                .setPositiveButton(R.string.got_it) { dialog,_ -> dialog.dismiss() }
                .show()
                .customized()
    }

    private fun saveNewSensorInfo() {
        val MIN_SAVING_TIME_MILLIS = 2000
        val startSavingTime = Date().time
        sensorManager.sensorAction = SensorAction.PAIR

        showActionPopup()

        doAsync {
            sensorsRecyclerViewAdapter.getSensorsList().find { it.isSelected }?.let { sensor ->
                SettingsManager.instance.set(Setting.StringType.SensorName, sensor.device.name)
                SettingsManager.instance.set(Setting.StringType.SensorAddress, sensor.device.address)
                SettingsManager.instance.set(Setting.IntType.SensorFirmwareVersion, 0)
            }
//            for (sensor in sensorsRecyclerViewAdapter.getSensorsList()) {
//                if (sensor.isSelected) {
//                    SettingsManager.instance.set(Setting.StringType.SensorName, sensor.device.name)
//                    SettingsManager.instance.set(Setting.StringType.SensorAddress, sensor.device.address)
//                    SettingsManager.instance.set(Setting.IntType.SensorFirmwareVersion, 0)
//                    break
//                }
//            }

            val timeToWait = MIN_SAVING_TIME_MILLIS - (Date().time - startSavingTime)
            if (timeToWait > 0) {
                Thread.sleep(timeToWait)
            }
            uiThread {
                closeActionPopup()
            }
        }
    }

    private fun showActionPopup() {
        sensorManager.sensorAction?.let { sensorAction ->
            sensorActionPopup = SensorActionPopup()
            val i = Intent(this, SensorActionPopup::class.java)
            when (sensorAction) {
                SensorAction.BLINK -> i.putExtra("actionName", resources.getString(R.string.blinking))
                SensorAction.PAIR -> i.putExtra("actionName", resources.getString(R.string.pairing))
                else -> Log.e("Sensor action", "Wrong value")
            }
            startActivityForResult(i, POPUP_REQUEST_CODE)
        }
    }

    private fun closeActionPopup() {
        sensorActionPopup?.let {
            finishActivity(POPUP_REQUEST_CODE)
            if (sensorManager.sensorAction == SensorAction.PAIR) {
                if (comingFromQuestions) {
                    startActivity(intentFor<Home>().clearTop())
                }
                if (intent.getBooleanExtra(EXTRA_SHOULD_CONNECT_AFTER_CLOSING, false)) {
                    if (SettingsManager.instance.get(Setting.StringType.SensorName).isNotBlank()) {
                        SensorManager.getInstance().startMeasure()
                    }
                }
                finish()
            }
        }
    }

    private fun setFirstUseProperties() {
        btnClose.text = resources.getString(R.string.later)
        btnClose.onClick {
            startActivity(intentFor<Home>().clearTop())
        }
    }

    private fun setLaterTimeUseProperties() {
        btnClose.text = resources.getString(R.string.close)
        btnClose.onClick { finish() }
    }

    fun enableConnectButton() {
        btnPair.isEnabled = true
        btnPair.alpha = 1f
    }

    private fun disableConnectButton() {
        btnPair.isEnabled = false
        btnPair.alpha = 0.24f
    }

    override fun onDestroy() {
        super.onDestroy()
        bluetoothAdapter?.cancelDiscovery()
        sensorManager.unregisterReceiver()
        sensorManager.sensorActionDelegate = null
        SensorDiscoveryManager.getInstance(this).stopAndKillDiscovery()
    }

//    override fun actionStarted() {
//        showActionPopup()
//    }
//
//    override fun actionFinished() {
//        closeActionPopup()
//    }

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

    override fun connectingToSensor() {
        startActivity<SensorActionPopup>("action" to SensorAction.BLINK.name)
    }

    override fun blinkingStarted() {
        LocalBroadcastManager.getInstance(this).sendBroadcast(Intent(Broadcast.BLINKING_STARTED.name))
    }

    override fun blinkingFinished() {
        LocalBroadcastManager.getInstance(this).sendBroadcast(Intent(Broadcast.BLINKING_FINISHED.name))
    }

    override fun pairingStarted() {
        startActivity<SensorActionPopup>("action" to SensorAction.PAIR.name)
    }

    override fun pairingFinished() {
        LocalBroadcastManager.getInstance(this).sendBroadcast(Intent(Broadcast.PAIRING_FINISHED.name))
    }
}