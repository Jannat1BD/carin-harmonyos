package com.lifesensegroup.carin.util

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.core.app.ActivityCompat
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.RequestCode
import com.lifesensegroup.carin.util.Utils.askForAccessFineLocationPermission
import java.util.*

object BluetoothUtils {

    val serviceUUID: UUID = UUID.fromString("00001523-3EDB-ECAC-9B4B-631F8A7F885E")
    val charUUID: UUID = UUID.fromString("00001525-3EDB-ECAC-9B4B-631F8A7F885E")

    fun askToTurnOnBluetoothIfNeeded(activity: Activity) {

        askForAccessFineLocationPermission(activity);
        val btManager = activity.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager?
        btManager?.adapter?.let {
            if (!it.isEnabled) {

                if (ActivityCompat.checkSelfPermission(
                        activity,
                        Manifest.permission.BLUETOOTH_CONNECT
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    //                                          int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        ActivityCompat.requestPermissions(
                            activity,
                            arrayOf(
                                Manifest.permission.BLUETOOTH_CONNECT,
                                Manifest.permission.BLUETOOTH_SCAN,
                                Manifest.permission.BLUETOOTH_ADMIN
                            ),
                            1
                        )
                    }

                }
                val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
                activity.startActivityForResult(enableBtIntent, RequestCode.ENABLE_BLUETOOTH.value)
            }
        } ?: Toast.makeText(activity, R.string.bluetooth_not_supported, Toast.LENGTH_SHORT).show()
    }
}