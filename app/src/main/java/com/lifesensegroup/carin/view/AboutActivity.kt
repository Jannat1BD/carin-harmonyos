package com.lifesensegroup.carin.view

import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.support.v7.app.AppCompatActivity
import android.util.Log
import com.lifesensegroup.carin.BuildConfig
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.License
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.model.Library
import kotlinx.android.synthetic.main.activity_about.*
import org.jetbrains.anko.doAsync
import org.jetbrains.anko.startActivity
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
            
        }

        setButtonsListeners()
    }

    override fun onResume() {
        super.onResume()
        setSensorMacAddress()
    }

    private fun loadLibraries(onDidComplete: ()-> Unit) {
        doAsync {
            val librariesTextFile = assets.open("libraries").bufferedReader().use {
                it.readText()
            }

            val jsonArray = try {
                JSONArray(librariesTextFile)
            } catch (e: JSONException){
                e.printStackTrace()
                return@doAsync
            }

            for (i in 0..(jsonArray.length()-1)){
                val libraryJson = jsonArray[i] as JSONObject
                val library = Library(
                        libraryJson.getString("name"),
                        libraryJson.getString("link"),
                        libraryJson.getString("copyright"),
                        try { License.valueOf(libraryJson.getString("license")).getText() } catch (e: IllegalArgumentException){""}
                        )
                librariesList.add(library)
            }
            uiThread {
                onDidComplete()
            }
        }
    }

    private fun setButtonsListeners(){
        btnClose.setOnClickListener { finish() }
        btnPairNewSensor.setOnClickListener { connectNewSensor() }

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

        btnAnko.setOnClickListener { openUriWithResource(R.string.anko_link) }
        btnButterKnife.setOnClickListener { openUriWithResource(R.string.butter_knife_link) }
        btnKotlinRealmExtensions.setOnClickListener { openUriWithResource(R.string.kotlin_realm_extensions_link) }
        btnMaterialCalendarView.setOnClickListener { openUriWithResource(R.string.material_calendar_view_link) }
        btnMPAndroidChart.setOnClickListener { openUriWithResource(R.string.mp_android_chart_link) }
        btnOkHttp.setOnClickListener { openUriWithResource(R.string.ok_http_link) }
        btnPicasso.setOnClickListener { openUriWithResource(R.string.picasso_link) }
        btnRealm.setOnClickListener { openUriWithResource(R.string.realm_link) }
    }

    private fun openUriWithResource(res: Int){
        val uri = Uri.parse(resources.getString(res))
        startActivity(Intent(Intent.ACTION_VIEW, uri))
    }

    private fun setSensorMacAddress(){
        val sensorAddress = SettingsManager().get(Setting.StringType.SensorAddress)
        tvSensorMacAddress.text = if (sensorAddress != "") sensorAddress else resources.getString(R.string.none)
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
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