package com.lifesensegroup.carin.view

//import android.Manifest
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
//import androidx.core.app.ActivityCompat
import androidx.fragment.app.DialogFragment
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
import org.jetbrains.anko.*
import org.jetbrains.anko.sdk25.coroutines.onClick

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


        BluetoothUtils.askToTurnOnBluetoothIfNeeded(this);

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

        btnInfo.onClick { showConnectionGuide() }
        btnPair.onClick { pairNewSensor() }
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

    private fun setBroadcastReceiver() {
        val filter = IntentFilter().also {
            it.addAction(Broadcast.BLINKING_ABORTED.name)
            it.addAction(Broadcast.PAIRING_ABORTED.name)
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
        BluetoothAdapter.getDefaultAdapter()?.let {
            if (packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)) {
                if (it.isEnabled) {
                    SensorDiscoveryManager.getInstance(this).shouldStartDiscovery()
                } else {


                    if (ActivityCompat.checkSelfPermission(
                            this,
                            Manifest.permission.BLUETOOTH_CONNECT
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        startActivityForResult(
                            Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE),
                            RequestCode.ENABLE_BLUETOOTH.value
                        )
                        // TODO: Consider calling
                        //    ActivityCompat#requestPermissions
                        // here to request the missing permissions, and then overriding
                        //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                        //                                          int[] grantResults)
                        // to handle the case where the user grants the permission. See the documentation
                        // for ActivityCompat#requestPermissions for more details.
                        //check android12+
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


                    }

                }
            }
           else
           {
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
                SensorVersion.PRO -> resources.getString(R.string.sensor_pairing_guide_sensor_v2_1)
                SensorVersion.MINI -> "No connenction needed"
                SensorVersion.TRAINING -> "No connenction needed"
            }
        } ?: resources.getString(R.string.sensor_pairing_guide_sensor_v2_1)

        AlertDialog.Builder(this)
                .setMessage(message)
                .setPositiveButton(R.string.got_it) { dialog,_ -> dialog.dismiss() }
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
            startActivity(intentFor<Home>().clearTop())
        }
        if (shouldConnectAfterClosing && SettingsManager.instance.get(Setting.StringType.SensorName).isNotBlank()) {
            SensorManager.getInstance().startMeasure()
        }
    }

    private fun setFirstUseProperties() {
        btnClose.text = resources.getString(R.string.later)
        btnClose.onClick {
            startActivity(intentFor<Home>().clearTop())
            finish();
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
        (blinkingPopupFragment as? DialogFragment)?.dismiss()
        blinkingPopupFragment = null
    }
}