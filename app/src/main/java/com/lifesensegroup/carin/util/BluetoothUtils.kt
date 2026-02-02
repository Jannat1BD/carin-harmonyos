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

    // NEW: Track if Bluetooth was previously enabled
    var wasBluetoothEnabled = true

    fun askToTurnOnBluetoothIfNeeded(activity: Activity) {
        askForAccessFineLocationPermission(activity)
        val btManager = activity.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager?
        btManager?.adapter?.let {
            if (!it.isEnabled) {
                // Check permissions first before showing dialog
                if (hasBluetoothConnectPermission(activity)) {
                    showBluetoothRequiredDialog(activity)
                } else {
                    requestBluetoothPermissions(activity)
                }
            } else {
                wasBluetoothEnabled = true
            }
        } ?: Toast.makeText(activity, R.string.bluetooth_not_supported, Toast.LENGTH_SHORT).show()
    }

    // NEW: Simple Bluetooth check
    fun isBluetoothEnabled(context: Context): Boolean {
        val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        return bluetoothAdapter != null && bluetoothAdapter.isEnabled
    }

    // NEW: Check if we have Bluetooth connect permission
    fun hasBluetoothConnectPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true // Permission not required before Android 12
        }
    }

    // NEW: Show dialog when Bluetooth is required
    fun showBluetoothRequiredDialog(activity: Activity) {
        androidx.appcompat.app.AlertDialog.Builder(activity)
            .setTitle("Bluetooth Required")
            .setMessage("Please enable Bluetooth to use sensor features")
            .setPositiveButton("Enable Bluetooth") { _, _ ->
                requestBluetoothEnable(activity)
            }
            .setNegativeButton("Continue Anyway") { dialog, _ ->
                dialog.dismiss()
                Toast.makeText(activity,
                    "Some features may not work without Bluetooth",
                    Toast.LENGTH_LONG).show()
            }
            .setCancelable(false)
            .show()
            .customized()
    }

    // NEW: Request Bluetooth permissions for Android 12+
    fun requestBluetoothPermissions(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.requestPermissions(
                activity,
                arrayOf(
                    Manifest.permission.BLUETOOTH_CONNECT,
                    Manifest.permission.BLUETOOTH_SCAN
                ),
                RequestCode.ENABLE_BLUETOOTH.value
            )
        } else {
            // For older versions, just try to enable Bluetooth
            requestBluetoothEnable(activity)
        }
    }

    // NEW: Request Bluetooth enable (with permission check)
    fun requestBluetoothEnable(activity: Activity) {
        // Check permission first
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!hasBluetoothConnectPermission(activity)) {
                Toast.makeText(activity,
                    "Please grant Bluetooth permission first",
                    Toast.LENGTH_LONG).show()
                requestBluetoothPermissions(activity)
                return
            }
        }

        try {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            activity.startActivityForResult(enableBtIntent, RequestCode.ENABLE_BLUETOOTH.value)
        } catch (e: SecurityException) {
            // Handle permission error
            Toast.makeText(activity,
                "Bluetooth permission required. Please grant permission in app settings.",
                Toast.LENGTH_LONG).show()
            // Open app settings
            val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            intent.data = android.net.Uri.parse("package:${activity.packageName}")
            activity.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(activity,
                "Failed to open Bluetooth settings: ${e.message}",
                Toast.LENGTH_SHORT).show()
        }
    }

    // NEW: Safe wrapper for Bluetooth operations
    fun safeBluetoothOperation(activity: Activity, operation: () -> Unit) {
        if (isBluetoothEnabled(activity)) {
            operation()
        } else {
            showBluetoothRequiredDialog(activity)
        }
    }

    // NEW: Check if Bluetooth is available (not null and enabled)
    fun isBluetoothAvailable(context: Context): Boolean {
        val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        return bluetoothAdapter != null && bluetoothAdapter.isEnabled
    }
}