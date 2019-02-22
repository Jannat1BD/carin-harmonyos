package com.lifesensegroup.carin.view

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.support.v4.content.ContextCompat
import android.support.v7.app.AlertDialog
import android.support.v7.app.AppCompatActivity
import android.support.v7.widget.LinearLayoutManager
import android.util.Log
import android.view.View
import android.widget.Toast
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.SensorsRecyclerViewAdapter
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.SensorAction
import com.lifesensegroup.carin.enumeration.SensorVersion
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.interfaces.SensorActionDelegate
import com.lifesensegroup.carin.interfaces.ShowScannedSensorsDelegate
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.manager.SensorManager
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.model.SensorItem
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.customized
import kotlinx.android.synthetic.main.activity_pair_new_sensor.*
import org.jetbrains.anko.clearTop
import org.jetbrains.anko.doAsync
import org.jetbrains.anko.intentFor
import org.jetbrains.anko.sdk25.coroutines.onClick
import org.jetbrains.anko.uiThread
import java.util.*

class PairNewSensor : AppCompatActivity(), SensorActionDelegate, ShowScannedSensorsDelegate {

    companion object {
        const val EXTRA_DEVICE_NAME = "device_name"
        const val EXTRA_DEVICE_ADDRESS = "device_address"
        const val EXTRA_COMING_FROM_QUESTIONS = "coming_from_questions"
        const val EXTRA_SHOULD_CONNECT_AFTER_CLOSING = "should_connect_after_closing"

        private const val REQUEST_ENABLE_BT = 1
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
        sensorManager = SensorManager.getInstance().init(this)
        bluetoothAdapter = sensorManager.bluetoothAdapter

        checkBluetoothConnection()

        rvSensorsList.layoutManager = LinearLayoutManager(this)
        rvSensorsList.adapter = sensorsRecyclerViewAdapter
        scanningProgressCircle.visibility = View.VISIBLE

        sensorManager.showScannedSensorsDelegate = this
        sensorManager.sensorActionDelegate = this

        btnInfo.onClick { showConnectionGuide() }
        btnPair.onClick { saveNewSensorInfo() }

        shouldStartScanning()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == Utils.REQUEST_COARSE_LOCATION_PERMISSIONS) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startScanning()
            } else {
                if (comingFromQuestions) {
                    startActivity(intentFor<Home>().clearTop())
                } else {
                    finish()
                }
            }
        }
    }

    private fun shouldStartScanning() {
        if (Build.VERSION.SDK_INT >= 23) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                startScanning()
            } else {
                Utils.askForAccessCoarseLocationPermission(this)
            }
        } else {
            startScanning()
        }
    }

    private fun startScanning() {
        sensorsRecyclerViewAdapter.clearList()
        sensorManager.discoveredSensors.clear()
        sensorManager.scanForSensors()
    }

    private fun checkBluetoothConnection() {
        bluetoothAdapter?.let {
            if (!it.isEnabled) {
                val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT)
            }
        } ?: Toast.makeText(this, R.string.bluetooth_not_supported, Toast.LENGTH_SHORT).show()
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
            for (sensor in sensorsRecyclerViewAdapter.sensorsList) {
                if (sensor.isSelected) {
                    SettingsManager.instance.set(Setting.StringType.SensorName, sensor.name)
                    SettingsManager.instance.set(Setting.StringType.SensorAddress, sensor.macAddress)
                    break
                }
            }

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

    override fun onDestroy() {
        super.onDestroy()
        bluetoothAdapter?.cancelDiscovery()
        sensorManager.unregisterReceiver()
        sensorManager.sensorActionDelegate = null
        sensorManager.showScannedSensorsDelegate = null
    }

    override fun actionStarted() {
        showActionPopup()
    }

    override fun actionFinished() {
        closeActionPopup()
    }

    override fun newSensorDiscovered(sensor: BluetoothDevice) {
        sensorsRecyclerViewAdapter.addSensor(SensorItem(sensor.name, sensor.address))
        if (scanningProgressCircle.visibility == View.VISIBLE) {
            scanningProgressCircle.visibility = View.GONE
        }
    }
}