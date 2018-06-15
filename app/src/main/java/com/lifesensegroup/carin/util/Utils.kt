package com.lifesensegroup.carin.util

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.content.pm.PackageManager
import android.support.v4.app.ActivityCompat
import android.support.v4.content.ContextCompat
import android.view.View
import android.view.inputmethod.InputMethodManager
import com.lifesensegroup.carin.BuildConfig
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.model.App
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.nio.charset.Charset
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

object Utils {

    val REQUEST_COARSE_LOCATION_PERMISSIONS = 1
    val REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSIONS = 2

    val dateFormatYMD = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val dateFormatYMDhms = SimpleDateFormat("yyyy-MM-dd-HHmmss", Locale.getDefault())
    val dateFormatYMDhmz = SimpleDateFormat("yyyy-MM-dd'T'HH:mmZZZZZ", Locale.getDefault())

    private const val mlFlOzUSConversion: Double = 29.5735295625
    private const val mlFlOzIUConversion: Double = 28.4130625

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

    enum class WeightUnit {
        Kg, Lbs
    }

    enum class LiquidVolumeUnit {
        Ml, FlOzUS, FlOzIU
    }

    private val mlUnitConversion : Map<LiquidVolumeUnit, Double> = mapOf(
            Pair(LiquidVolumeUnit.Ml, 1.0),
            Pair(LiquidVolumeUnit.FlOzUS, mlFlOzUSConversion),
            Pair(LiquidVolumeUnit.FlOzIU, mlFlOzIUConversion)
    )

    private const val kgLbsConversion: Double = 0.45359237

    fun convert(value: Int, targetUnit: WeightUnit) : Int {
        when(targetUnit){
            WeightUnit.Kg -> return (value * kgLbsConversion).toInt()
            WeightUnit.Lbs -> return (value / kgLbsConversion).toInt()
        }
    }

    fun getStringFromDate(date: Date, dateFormat: SimpleDateFormat) : String {
        dateFormat.timeZone = TimeZone.getDefault()
        return dateFormat.format(date)
    }

    fun getDateFromString(string: String, dateFormat: SimpleDateFormat) : Date? {
        dateFormat.timeZone = TimeZone.getDefault()
        try {
            return dateFormat.parse(string)
        } catch (e : ParseException){
            e.printStackTrace()
            return null
        }
    }

    fun Date.convertToString(dateFormat: SimpleDateFormat) : String {
        dateFormat.timeZone = TimeZone.getDefault()
        return dateFormat.format(this)
    }

    fun elapsedDaysBetweenDate(minimumDays: Int, dateBefore: Date, dateAfter: Date) : Boolean {
        val calDateBefore = GregorianCalendar(dateBefore.year, dateBefore.month, dateBefore.day)
        val calDateAfter = GregorianCalendar(dateAfter.year, dateAfter.month, dateAfter.day)
        val dateBeforeTime = calDateBefore.timeInMillis
        val dateAfterTime = calDateAfter.timeInMillis
        val dateDifference = dateAfterTime - dateBeforeTime
        val minimumTimeDifference = minimumDays * 1000 * 60 * 60 * 24

        return (dateDifference >= minimumTimeDifference)
    }

    fun checkIfAppFirstTimeInstalled() : Boolean{
        val appFirstTimeInstalled = !SettingsManager.getInstance().didSentAppInstalledLog()
        if(appFirstTimeInstalled){
            SettingsManager.getInstance().lastSavedAppBuild = BuildConfig.VERSION_CODE
            DBManager.getInstance().createLog("app_installed", SettingsManager.getInstance().lastSavedAppBuild, Date(), "android_" + BuildConfig.VERSION_NAME)
            SettingsManager.getInstance().didSentAppInstalledLog(true)
        }
        return appFirstTimeInstalled
    }

    fun checkIfAppUpdated(){
        val lastSavedAppBuild = SettingsManager.getInstance().lastSavedAppBuild
        val currentAppBuild = BuildConfig.VERSION_CODE
        if(currentAppBuild > lastSavedAppBuild){
            DBManager.getInstance().createLog("app_updated", currentAppBuild, Date(), "android_" + BuildConfig.VERSION_NAME)
            SettingsManager.getInstance().lastSavedAppBuild = currentAppBuild
        }
    }

    fun getYearsBetween(dateBefore: Date, dateAfter: Date) : Int {
        val timeDifference: Long = dateAfter.time - dateBefore.time
        val years: Long = timeDifference / (1000L * 60L * 60L * 24L * 365L)
        return years.toInt()
    }

    fun hideKeyboard(view: View){
        val inputMethodManager = App.getContext().getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
    }

    fun convertLiquidVolumeFromMlTo(unit: LiquidVolumeUnit, quantity: Int) : Int {
        mlUnitConversion[unit]?.let {
            return(quantity / it).roundToInt()
        }
        return quantity
    }

    fun convertLiquidVolumeToMlFrom(unit: LiquidVolumeUnit, quantity: Int) : Int {
        mlUnitConversion[unit]?.let {
            return (quantity * it).roundToInt()
        }
        return quantity
    }

    @Throws(JSONException::class)
    fun getJsonObjectByAssetUri(uri: String): JSONObject {
        val jsonString = loadJSONFromAsset(uri)
        return JSONObject(jsonString)
    }

    fun loadJSONFromAsset(uri: String): String? {
        val json: String
        try {
            val inputStream = App.getContext().assets.open(uri)
            val size = inputStream.available()
            val buffer = ByteArray(size)
            inputStream.read(buffer)
            inputStream.close()
            json = String(buffer, Charset.forName("UTF-8"))
        } catch (ex: IOException) {
            ex.printStackTrace()
            return null
        }

        return json
    }
}