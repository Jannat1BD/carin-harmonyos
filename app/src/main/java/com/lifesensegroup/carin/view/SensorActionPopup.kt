package com.lifesensegroup.carin.view

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.Broadcast
import com.lifesensegroup.carin.enumeration.SensorAction
import com.lifesensegroup.carin.util.Utils
import kotlinx.android.synthetic.main.activity_sensor_action_popup.*

class SensorActionPopup : AppCompatActivity() {

    private var broadcastReceiver: BroadcastReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sensor_action_popup)

        val action = intent.getStringExtra("action")
        when (action) {
            SensorAction.BLINK.name -> {
                setBroadcastReceiverForBlinking()
                tvActionName.text = getString(R.string.connecting)
            }
            SensorAction.PAIR.name -> {
                setBroadCastReceiverForPairing()
                tvActionName.text = getString(R.string.pairing)
            }
            else -> Log.d("Action", "Not valid")
        }

        Utils.setCompactPopupDimensions(this)
    }

    private fun setBroadcastReceiverForBlinking() {
        val filter = IntentFilter().also {
            it.addAction(Broadcast.BLINKING_STARTED.name)
            it.addAction(Broadcast.BLINKING_FINISHED.name)
        }
        broadcastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                intent?.action?.let { action ->
                    when (action) {
                        Broadcast.BLINKING_STARTED.name -> tvActionName.text = getString(R.string.blinking)
                        Broadcast.BLINKING_FINISHED.name -> finish()
                    }
                }
            }
        }
        broadcastReceiver?.let {
            LocalBroadcastManager.getInstance(this).registerReceiver(it, filter)
        }
    }

    private fun setBroadCastReceiverForPairing() {
        val filter = IntentFilter(Broadcast.PAIRING_FINISHED.name)
        broadcastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                intent?.action?.let { action ->
                    if (action == Broadcast.PAIRING_FINISHED.name) {
                        // TODO
                    }
                }
            }
        }
        broadcastReceiver?.let {
            LocalBroadcastManager.getInstance(this).registerReceiver(it, filter)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        broadcastReceiver?.let {
            LocalBroadcastManager.getInstance(this).unregisterReceiver(it)
        }
    }
}