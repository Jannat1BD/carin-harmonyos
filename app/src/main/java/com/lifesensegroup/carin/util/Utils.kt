package com.lifesensegroup.carin.util

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.DialogInterface
import android.content.pm.PackageManager
import android.support.v4.app.ActivityCompat
import android.support.v4.content.ContextCompat
import com.lifesensegroup.carin.R
import java.text.SimpleDateFormat
import java.util.*

object Utils {

    val REQUEST_COARSE_LOCATION_PERMISSIONS = 1
    val REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSIONS = 2

    val dateFormatYMD = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val dateFormatYMDhms = SimpleDateFormat("yyyy-MM-dd-HHmmss", Locale.getDefault())

    fun askForAccessCoarseLocationPermission(activity: Activity) {
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED)
        {
            val dialog = AlertDialog.Builder(activity).create()
            dialog.setMessage(activity.resources.getText(R.string.access_coarse_location_permission_reason))
            dialog.setButton(DialogInterface.BUTTON_POSITIVE, activity.resources.getText(R.string.got_it), { _ , _ ->
                    ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION), REQUEST_COARSE_LOCATION_PERMISSIONS)
                }
            )
            dialog.show()
        }
    }
    fun askForWriteExternalStoragePermission(activity:Activity) {
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED)
        {
            val dialog = AlertDialog.Builder(activity).create()
            dialog.setMessage(activity.resources.getText(R.string.write_external_storage_permission_reason))
            dialog.setButton(DialogInterface.BUTTON_POSITIVE, activity.resources.getText(R.string.got_it), { _ , _ ->
                    ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSIONS)
                }
            )
            dialog.show()
        }
    }

    enum class WeightUnit{
        Kg, Lbs
    }

    private const val kgLbsConversion: Double = 0.45359237

    fun convert(value: Int, targetUnit: WeightUnit) : Int {
        when(targetUnit){
            WeightUnit.Kg -> return (value * kgLbsConversion).toInt()
            WeightUnit.Lbs -> return (value / kgLbsConversion).toInt()
        }
    }

    fun getStringFromDate(date: Date): String {
        val tz = TimeZone.getDefault()
        val df = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.getDefault())
        df.timeZone = tz
        return df.format(date)
    }
}