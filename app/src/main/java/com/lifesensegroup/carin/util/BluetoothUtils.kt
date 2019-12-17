package com.lifesensegroup.carin.util

import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.RequestCode
import java.util.*

object BluetoothUtils {

    val serviceUUID: UUID = UUID.fromString("00001523-3EDB-ECAC-9B4B-631F8A7F885E")
    val charUUID: UUID = UUID.fromString("00001525-3EDB-ECAC-9B4B-631F8A7F885E")

    fun askToTurnOnBluetoothIfNeeded(activity: Activity) {
        val btManager = activity.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager?
        btManager?.adapter?.let {
            if (!it.isEnabled) {
                val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                activity.startActivityForResult(enableBtIntent, RequestCode.ENABLE_BLUETOOTH.value)
            }
        } ?: Toast.makeText(activity, R.string.bluetooth_not_supported, Toast.LENGTH_SHORT).show()
    }
}