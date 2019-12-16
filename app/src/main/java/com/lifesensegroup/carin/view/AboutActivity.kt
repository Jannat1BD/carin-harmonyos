package com.lifesensegroup.carin.view

import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.graphics.Paint
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import android.util.Log
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.lifesensegroup.carin.BuildConfig
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.LibrariesAdapter
import com.lifesensegroup.carin.enumeration.License
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.SensorFirmwareUpdateManager
import com.lifesensegroup.carin.manager.SensorManager
import com.lifesensegroup.carin.model.Library
import kotlinx.android.synthetic.main.activity_about.*
import no.nordicsemi.android.dfu.DfuServiceInitiator
import org.jetbrains.anko.doAsync
import org.jetbrains.anko.startActivity
import org.jetbrains.anko.toast
import org.jetbrains.anko.uiThread
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.lang.IllegalArgumentException

class AboutActivity : AppCompatActivity() {

    private val REQUEST_ENABLE_BT = 0
    private val REQUEST_CONNECT_DEVICE_BT = 1

    private var librariesList = emptyList<Library>().toMutableList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        tvApacheLicense.paintFlags += Paint.UNDERLINE_TEXT_FLAG
        tvMITLicense.paintFlags += Paint.UNDERLINE_TEXT_FLAG
        tvAppVersion.text = BuildConfig.VERSION_NAME

        loadLibraries {
            rvLibraries.layoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)
            rvLibraries.adapter = LibrariesAdapter(this, librariesList)
        }

        setUpdateFirmwareButton()
        setButtonsListeners()
        setSensorInfo()
        setPairSensorButton()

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

    private fun loadLibraries(onDidComplete: ()-> Unit) {
        doAsync {
            val librariesTextFile = assets.open("libraries.json").bufferedReader().use {
                it.readText()
            }

            val jsonArray = try {
                JSONArray(librariesTextFile)
            } catch (e: JSONException){
                e.printStackTrace()
                return@doAsync
            }

            for (i in 0 until jsonArray.length()){
                val libraryJson = jsonArray[i] as JSONObject
                val library = Library(
                        libraryJson.getString("name"),
                        libraryJson.getString("link"),
                        libraryJson.getString("copyright"),
                        try { License.valueOf(libraryJson.getString("license")).getText() } catch (e: IllegalArgumentException){""})
                librariesList.add(library)
            }

            uiThread {
                onDidComplete()
            }
        }
    }

    private fun setButtonsListeners(){
        btnClose.setOnClickListener { finish() }
        btnPairNewSensorElevatedFilled.setOnClickListener { connectNewSensor() }
        btnPairNewSensorOutlined.setOnClickListener { connectNewSensor() }

        tvTermsAndConditions.setOnClickListener { startActivity<TermsAndConditions>() }
        tvPrivacyPolicy.setOnClickListener { startActivity<PrivacyPolicy>() }
        tvApacheLicense.setOnClickListener {
            startActivity<LicensePopupActivity>(
                    "title" to resources.getString(R.string.apache_license),
                    "text" to resources.getString(R.string.apache_license_text)
            )
        }
        tvMITLicense.setOnClickListener {
            startActivity<LicensePopupActivity>(
                    "title" to resources.getString(R.string.mit_license),
                    "text" to resources.getString(R.string.mit_license_text)
            )
        }
    }

    private fun setSensorInfo(){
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

    private fun connectNewSensor(){
        BluetoothAdapter.getDefaultAdapter()?.let {
            if (it.isEnabled){
                startActivityForResult(Intent(this@AboutActivity, PairNewSensor::class.java), REQUEST_CONNECT_DEVICE_BT)
            } else {
                startActivityForResult(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE), REQUEST_ENABLE_BT)
            }
        } ?: (
                AlertDialog.Builder(this@AboutActivity)
                .setMessage(R.string.bluetooth_not_supported)
                .setPositiveButton(R.string.got_it, null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show()
                )
    }

    private fun launchDeviceSearch(){
        startActivityForResult(Intent(this@AboutActivity, PairNewSensor::class.java), REQUEST_CONNECT_DEVICE_BT)
    }

    private fun setUpdateFirmwareButton() {
        if (SensorFirmwareUpdateManager.sensorUpdateAvailable()){
            btnUpdateSensorFirmware.visibility = View.VISIBLE
            btnUpdateSensorFirmware.setOnClickListener {
                if (SensorManager.getInstance().isConnected) {
                    SensorManager.getInstance().tryToUpdateSensorFirmware(SensorFirmwareUpdateAlert(this@AboutActivity, SensorFirmwareUpdateManager.sensorUpdateVersions()))
                } else {
                    toast(R.string.sensor_needs_to_be_connected)
                }
            }
        } else {
            btnUpdateSensorFirmware.visibility = View.GONE
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_OK) return
        when (requestCode){
            REQUEST_ENABLE_BT -> launchDeviceSearch()
            REQUEST_CONNECT_DEVICE_BT -> {
                val name = data?.getStringExtra(PairNewSensor.EXTRA_DEVICE_NAME)
                val address = data?.getStringExtra(PairNewSensor.EXTRA_DEVICE_ADDRESS)
                Log.d("Extra tvName", name)
                Log.d("Extra tvAddress", address)
            }
        }
    }
}