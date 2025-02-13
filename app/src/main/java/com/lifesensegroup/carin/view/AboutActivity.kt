package com.lifesensegroup.carin.view

import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Paint
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import android.view.View
import android.widget.Toast
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.RecyclerView
import com.lifesensegroup.carin.BuildConfig
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.LibrariesAdapter
import com.lifesensegroup.carin.enumeration.Broadcast
import com.lifesensegroup.carin.enumeration.License
import com.lifesensegroup.carin.enumeration.RequestCode
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.SensorFirmwareUpdateManager
import com.lifesensegroup.carin.manager.SensorManager
import com.lifesensegroup.carin.model.Library
import kotlinx.android.synthetic.main.activity_about.*
import kotlinx.coroutines.*
import no.nordicsemi.android.dfu.DfuServiceInitiator
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.lang.IllegalArgumentException

class AboutActivity : AppCompatActivity() {

    private var broadcastReceiver: BroadcastReceiver? = null

    private var librariesList = emptyList<Library>().toMutableList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        tvApacheLicense.paintFlags += Paint.UNDERLINE_TEXT_FLAG
        tvMITLicense.paintFlags += Paint.UNDERLINE_TEXT_FLAG
        tvAppVersion.text = BuildConfig.VERSION_NAME

        // Load libraries with coroutines
        loadLibraries {
            rvLibraries.layoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)
            rvLibraries.adapter = LibrariesAdapter(this, librariesList)
        }

        setUpdateFirmwareButton()
        setButtonsListeners()
        setSensorInfo()
        setPairSensorButton()
        setBroadcastReceiver()

        // Enable Notification Channel for Android OREO
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            DfuServiceInitiator.createDfuNotificationChannel(applicationContext)
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            setUpdateFirmwareButton()
            setSensorInfo()
            setPairSensorButton()
        }
    }

    private fun setBroadcastReceiver() {
        val filter = IntentFilter(Broadcast.PAIRING_FINISHED.name)
        broadcastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                intent?.action?.let { action ->
                    when (action) {
                        Broadcast.PAIRING_FINISHED.name -> Toast.makeText(this@AboutActivity, R.string.sensor_paired, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
        broadcastReceiver?.let {
            LocalBroadcastManager.getInstance(this).registerReceiver(it, filter)
        }
    }

    private fun loadLibraries(onDidComplete: () -> Unit) {
        // Launch a coroutine to handle background tasks
        CoroutineScope(Dispatchers.IO).launch {
            val librariesTextFile = assets.open("libraries.json").bufferedReader().use {
                it.readText()
            }

            val jsonArray = try {
                JSONArray(librariesTextFile)
            } catch (e: JSONException) {
                e.printStackTrace()
                return@launch
            }

            val libraryList = mutableListOf<Library>()
            for (i in 0 until jsonArray.length()) {
                val libraryJson = jsonArray[i] as JSONObject
                val library = Library(
                    libraryJson.getString("name"),
                    libraryJson.getString("link"),
                    libraryJson.getString("copyright"),
                    try { License.valueOf(libraryJson.getString("license")).getText() } catch (e: IllegalArgumentException) { "" }
                )
                libraryList.add(library)
            }

            // Switch to the main thread to update the UI
            withContext(Dispatchers.Main) {
                librariesList.clear()
                librariesList.addAll(libraryList)
                onDidComplete()
            }
        }
    }

    private fun setButtonsListeners() {
        btnClose.setOnClickListener { finish() }
        btnPairNewSensorElevatedFilled.setOnClickListener { shouldStartPairNewSensor() }
        btnPairNewSensorOutlined.setOnClickListener { shouldStartPairNewSensor() }

        tvTermsAndConditions.setOnClickListener {
            startActivity(Intent(this, TermsAndConditions::class.java))
        }
        tvPrivacyPolicy.setOnClickListener {
            startActivity(Intent(this, PrivacyPolicy::class.java))
        }
        tvApacheLicense.setOnClickListener {
            startActivity(Intent(this, LicensePopupActivity::class.java).apply {
                putExtra("title", resources.getString(R.string.apache_license))
                putExtra("text", resources.getString(R.string.apache_license_text))
            })
        }
        tvMITLicense.setOnClickListener {
            startActivity(Intent(this, LicensePopupActivity::class.java).apply {
                putExtra("title", resources.getString(R.string.mit_license))
                putExtra("text", resources.getString(R.string.mit_license_text))
            })
        }
    }

    private fun setSensorInfo() {
        val sensorAddress = SettingsManager().get(Setting.StringType.SensorAddress)
        if (sensorAddress != "") {
            imgCarinSensorBig.setImageResource(R.drawable.ic_carin_sensor_only_border_thick2)
            tvSensorMacAddressValue.text = sensorAddress
        } else {
            imgCarinSensorBig.setImageResource(R.drawable.ic_carin_sensor_only_border_thick2_barred)
            tvSensorMacAddressValue.text = "- -"
        }
        val sensorSoftwareVersion = SettingsManager.instance.get(Setting.IntType.SensorFirmwareVersion)
        tvSensorSoftwareVersionValue.text = if (sensorSoftwareVersion != 0) sensorSoftwareVersion.toString() else "- -"
    }

    private fun setPairSensorButton() {
        if (SettingsManager().get(Setting.StringType.SensorAddress) != "") {
            btnPairNewSensorElevatedFilled.visibility = View.INVISIBLE
            btnPairNewSensorOutlined.visibility = View.VISIBLE
        } else {
            btnPairNewSensorOutlined.visibility = View.INVISIBLE
            btnPairNewSensorElevatedFilled.visibility = View.VISIBLE
        }
    }

    private fun shouldStartPairNewSensor() {
        BluetoothAdapter.getDefaultAdapter()?.let {
            if (it.isEnabled) {
                startActivity(Intent(this, PairNewSensor::class.java))
            } else {
                startActivityForResult(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE), RequestCode.ENABLE_BLUETOOTH.value)
            }
        } ?: (
                AlertDialog.Builder(this@AboutActivity)
                    .setMessage(R.string.bluetooth_not_supported)
                    .setPositiveButton(R.string.got_it, null)
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .show()
                )
    }

    private fun setUpdateFirmwareButton() {
        if (SensorFirmwareUpdateManager.sensorUpdateAvailable()) {
            btnUpdateSensorFirmware.visibility = View.VISIBLE
            btnUpdateSensorFirmware.setOnClickListener {
                if (SensorManager.getInstance().isConnected) {
                    SensorManager.getInstance().tryToUpdateSensorFirmware(SensorFirmwareUpdateAlert(this@AboutActivity, SensorFirmwareUpdateManager.sensorUpdateVersions()))
                } else {
                    Toast.makeText(this, R.string.sensor_needs_to_be_connected, Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            btnUpdateSensorFirmware.visibility = View.GONE
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            RequestCode.ENABLE_BLUETOOTH.value -> {
                if (resultCode == Activity.RESULT_OK) {
                    shouldStartPairNewSensor()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        broadcastReceiver?.let {
            LocalBroadcastManager.getInstance(this).unregisterReceiver(it)
        }
    }
}
