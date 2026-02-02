package com.lifesensegroup.carin.util
import com.lifesensegroup.carin.BuildConfig
import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.DisplayMetrics
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AlertDialog
import androidx.constraintlayout.widget.Constraints
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.lifesensegroup.carin.manager.*
import com.lifesensegroup.carin.model.Appl
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.*
import com.lifesensegroup.carin.view.PairNewSensor
import java.io.File
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt
import org.joda.time.DateTime
import org.json.JSONException
import java.io.IOException
import java.nio.charset.Charset
import org.json.JSONObject
import java.util.concurrent.TimeUnit





object Utils {

    private const val PREFS_NAME = "app_prefs"
    private const val KEY_LAST_VERSION = "last_version_code"

    const val MILLIS_IN_A_SECOND: Long = 1000
    const val MILLIS_IN_A_MINUTE: Long = 60 * MILLIS_IN_A_SECOND
    const val MILLIS_IN_A_HOUR: Long = 60 * MILLIS_IN_A_MINUTE
    const val MILLIS_IN_A_DAY: Long = 24 * MILLIS_IN_A_HOUR
    const val MILLIS_IN_A_YEAR: Long = 1000L * 60 * 60 * 24 * 365
    val dateFormatYMD = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val dateFormatYMDhmz: SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd HH:mmZ", Locale.getDefault())

    val sensorDateFormatHMS = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    val csvDateFormatYMD = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
    val csvHourFormatHM = SimpleDateFormat("HH:mm", Locale.getDefault())

    val dateFormatStandardDMY = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())


    // --- Installation / Version Helpers ---
    fun isFirstTimeInstalled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastVersionCode = prefs.getInt(KEY_LAST_VERSION, -1)
        val currentVersionCode = try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            pInfo.longVersionCode.toInt()
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
            return false
        }

        return if (lastVersionCode == -1) {
            prefs.edit().putInt(KEY_LAST_VERSION, currentVersionCode).apply()
            true
        } else {
            false
        }
    }

    fun isAppUpdated(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastVersionCode = prefs.getInt(KEY_LAST_VERSION, -1)
        val currentVersionCode = try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            pInfo.longVersionCode.toInt()
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
            return false
        }

        return if (lastVersionCode != -1 && lastVersionCode != currentVersionCode) {
            prefs.edit().putInt(KEY_LAST_VERSION, currentVersionCode).apply()
            true
        } else {
            false
        }
    }

    // --- Connectivity ---
    fun isConnectedToInternet(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        } else {
            @Suppress("DEPRECATION")
            val networkInfo = connectivityManager.activeNetworkInfo ?: return false
            @Suppress("DEPRECATION")
            networkInfo.isConnected
        }
    }

    fun sharedPreferencesFileExists(): Boolean {
        val file = File("${Appl.context().applicationInfo.dataDir}/shared_prefs/${Appl.context().packageName}_preferences.xml")
        return file.exists()
    }

    // --- UUID ---
    fun createUUIDIfNecessary() {
        if (SettingsManager.instance.get(Setting.StringType.UUID) == "") {
            SettingsManager.instance.set(
                Setting.StringType.UUID,
                UUID.randomUUID().toString().uppercase()
            )
        }
    }

    // --- Integer List Helper ---
    fun intListFrom(first: Int, last: Int): List<Int> {
        return (first..last).toList()
    }

    // --- Permissions Helpers ---
    fun askForAccessFineLocationPermission(activity: Activity) {
        ActivityCompat.requestPermissions(
            activity,
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
            1
        )
    }

    fun askForWriteExternalStoragePermission(activity: Activity) {
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            val dialog = AlertDialog.Builder(activity)
                .setMessage(activity.resources.getText(R.string.write_external_storage_permission_reason))
                .setPositiveButton(Appl.context().resources.getText(R.string.got_it)) { _, _ ->
                    ActivityCompat.requestPermissions(
                        activity,
                        arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
                        RequestCode.REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSIONS.value
                    )
                }
                .show()
            dialog.customized()
        }
    }

    // --- Keyboard Helper ---
    fun hideKeyboard(view: View) {
        val inputMethodManager = Appl.context().getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.hideSoftInputFromWindow(view.windowToken, 0)
    }

    // --- Date & Time Helpers ---
    fun getMillisFromDateStringHMS(dateString: String): Long {
        val dateComponents = dateString.split(":")
        var millis: Long = 0
        millis += dateComponents[0].toInt() * MILLIS_IN_A_HOUR
        millis += dateComponents[1].toInt() * MILLIS_IN_A_MINUTE
        millis += dateComponents[2].toInt() * MILLIS_IN_A_SECOND
        return millis
    }

    fun getCycleEndDate(startDate: Date): Date {
        return Date(startDate.time + MILLIS_IN_A_DAY * CycleManager.DAYS_PER_CYCLE)
    }
    fun getTimeIntervalHMSfrom(seconds: Long) : String {
        val hh = TimeUnit.SECONDS.toHours(seconds)
        val mm = TimeUnit.SECONDS.toMinutes(seconds - TimeUnit.HOURS.toSeconds(hh))
        val ss = TimeUnit.SECONDS.toSeconds(seconds - TimeUnit.HOURS.toSeconds(hh) - TimeUnit.MINUTES.toSeconds(mm))
        return String.format("%02d:%02d:%02d", hh, mm, ss)
    }



    fun getDateFromString(string: String, dateFormat: SimpleDateFormat): Date? {
        dateFormat.timeZone = TimeZone.getDefault()
        return try {
            dateFormat.parse(string)
        } catch (e: ParseException) {
            e.printStackTrace()
            null
        }
    }

    fun getHoursAndMinutesFrom(numberOfMinutes: Int): Pair<Int, Int> {
        val hour = (numberOfMinutes / 60).let { if (it >= 24) it - 24 else it }
        val minutes = numberOfMinutes % 60
        return Pair(hour, minutes)
    }

    fun getYearsBetween(dateBefore: Date, dateAfter: Date): Int {
        val timeDifference: Long = dateAfter.time - dateBefore.time
        return (timeDifference / MILLIS_IN_A_YEAR).toInt()
    }

    fun showShouldNotMeasureDialog(activity: Activity) {
        AlertDialog.Builder(activity)
            .setTitle(R.string.start_measuring)
            .setMessage(R.string.should_not_measure)
            .setPositiveButton(R.string.start_anyway) { dialog, _ ->
                dialog.dismiss()
                showStartMeasuringDialog(activity)  // This calls the measuring dialog
            }
            .setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
            .show()
            .customized()
    }

    // --- Sensor Data Helpers ---
    @Throws(ArrayIndexOutOfBoundsException::class)
    fun getSensorDataKeyFrom(string: String): String {
        return string.split(":")[0].replace("{", "").replace("\"", "")
    }

    @Throws(ArrayIndexOutOfBoundsException::class)
    fun getSensorDataValueFrom(string: String): String {
        return string.split(":")[1].replace("}", "").replace("\"", "")
    }

    // --- Conversion Helpers ---
    fun convert(value: Int, from: WeightUnit, to: WeightUnit): Int {
        return (value * from.conversionRate / to.conversionRate).roundToInt()
    }

    fun convert(value: Int, from: LiquidVolumeUnit, to: LiquidVolumeUnit): Int {
        return (value * from.conversionRate / to.conversionRate).roundToInt()
    }

    // --- Questions / Fragments ---
    fun getUnansweredQuestions(): List<Question> {
        return Question.values().filter { !SettingsManager.instance.get(it) }
    }

    fun getUnansweredQuestionsFragments(): List<Fragment> {
        return getUnansweredQuestions().map { it.getFragment() }
    }


    fun sharedPreferencesFileDoesExist() : Boolean {
        val file = File(Appl.context().applicationInfo.dataDir + "/shared_prefs/" + Appl.context().packageName + "_preferences.xml")
        return file.exists()
    }

    fun showStartSyncDialog(activity: Activity) {
        if (!SettingsManager.instance.get(Setting.StringType.SensorName).isBlank()) {
            AlertDialog.Builder(activity)
                .setTitle("start sync")
                .setMessage("get all the events from the sensor hardware")
                .setPositiveButton(R.string.start) { _,_ ->
                    // NEW: Use safe Bluetooth wrapper
                    BluetoothUtils.safeBluetoothOperation(activity) {
                        SensorManager.getInstance().startSync()
                    }
                }
                .setNegativeButton(R.string.cancel) { dialog,_ -> dialog.dismiss() }
                .show()
                .customized()
        } else {
            AlertDialog.Builder(activity)
                .setTitle("start sync")

                .setMessage(R.string.start_measuring_no_sensor_details)
                .setPositiveButton(R.string.pair_and_start) { _,_ ->
                    val i = Intent(activity, PairNewSensor::class.java)
                    i.putExtra(PairNewSensor.EXTRA_SHOULD_CONNECT_AFTER_CLOSING, true)
                    activity.startActivity(i)
                }
                .setNeutralButton(R.string.cancel) { dialog,_ -> dialog.dismiss() }
                .setMessage(R.string.start_measuring_no_sensor_details)

                .show()
                .customized()
        }
    }



    fun getDateApproximatedToHourFrom(date: Date) : Date { val dateTime = DateTime(date)
        val year = dateTime.year().get()
        val month = dateTime.monthOfYear().get()
        val day = dateTime.dayOfMonth().get()
        val hour = dateTime.hourOfDay().get()
        return DateTime(year, month, day, hour, 0).toDate()
    }




    fun showStartMeasuringDialog(activity: Activity) {
        if (!SettingsManager.instance.get(Setting.StringType.SensorName).isBlank()) {
            AlertDialog.Builder(activity)
                .setTitle(R.string.start_measuring)
                .setMessage(R.string.start_measuring_details)
                .setPositiveButton(R.string.start) { _, _ ->
                    // NEW: Use safe Bluetooth wrapper
                    BluetoothUtils.safeBluetoothOperation(activity) {
                        // Create cycle first
                        val newCycle = CycleManager.instance.createNewCycle()
                        val cycleNumber = (newCycle.number ?: 1L).toInt()

                        // Update settings
                        SettingsManager.instance.set(Setting.BooleanType.HasEverMeasured, true)
                        SettingsManager.instance.set(Setting.IntType.LastCycleNumber, cycleNumber)

                        // Then call SensorManager
                        SensorManager.getInstance().startMeasure()
                    }
                }
                .setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
                .show()
                .customized()
        } else {
            AlertDialog.Builder(activity)
                .setTitle(R.string.start_measuring)
                .setMessage(R.string.start_measuring_no_sensor_details)
                .setPositiveButton(R.string.pair_and_start) { _, _ ->
                    val i = Intent(activity, PairNewSensor::class.java)
                    i.putExtra(PairNewSensor.EXTRA_SHOULD_CONNECT_AFTER_CLOSING, true)
                    activity.startActivity(i)
                }
                .setNegativeButton(R.string.start_without_sensor) { _, _ ->
                    // NEW: Use safe Bluetooth wrapper
                    BluetoothUtils.safeBluetoothOperation(activity) {
                        SensorManager.getInstance().startMeasure()
                    }
                }
                .setNeutralButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
                .show()
                .customized()
        }
    }




    fun checkIfAppFirstTimeInstalled() : Boolean {
        val appFirstTimeInstalled = !(SettingsManager.instance.get(Setting.BooleanType.DidSendAppInstalledDBEntry))
        if(appFirstTimeInstalled){
            SettingsManager.instance.set(Setting.IntType.LastSavedAppBuild, BuildConfig.VERSION_CODE)
            //DBManager.instance.createDBEntry(DBEntryType.AppInstalled, SettingsManager.instance.get(Setting.IntType.LastSavedAppBuild), Date(), "android_" + BuildConfig.VERSION_NAME)
            SettingsManager.instance.set(Setting.BooleanType.DidSendAppInstalledDBEntry, true)
        }
        return appFirstTimeInstalled
    }


    fun checkIfAppUpdated(){
        val lastSavedAppBuild = SettingsManager.instance.get(Setting.IntType.LastSavedAppBuild)
        val currentAppBuild = BuildConfig.VERSION_CODE
        if(currentAppBuild > lastSavedAppBuild){
            //DBManager.instance.createDBEntry(DBEntryType.AppUpdated, currentAppBuild, Date(), "android_" + BuildConfig.VERSION_NAME)
            SettingsManager.instance.set(Setting.IntType.LastSavedAppBuild, currentAppBuild)
        }
    }

    fun getCalendarFromString(string: String, dateFormat: SimpleDateFormat) : Calendar? {
        val calendar = Calendar.getInstance()
        try {
            calendar.time = dateFormat.parse(string)
            return calendar
        } catch (e: ParseException) {
            e.printStackTrace()
            return null
        }
    }


    fun getStringFromDate(date: Date, dateFormat: SimpleDateFormat) : String {
        dateFormat.timeZone = TimeZone.getDefault()
        return dateFormat.format(date)
    }


    @Throws(JSONException::class)
    fun getJsonObjectByAssetUri(uri: String): JSONObject {
        val jsonString = loadJSONFromAsset(uri)
        return JSONObject(jsonString)
    }

    fun loadJSONFromAsset(uri: String): String? {
        val json: String
        try {
            val inputStream = Appl.context().assets.open(uri)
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

    // --- UI / Popup Helpers ---
    fun setPopupDimensions(activity: Activity) {
        val dm = DisplayMetrics()
        activity.windowManager.defaultDisplay.getMetrics(dm)
        val windowWidth = dm.widthPixels
        val popupWidth = minOf(windowWidth - 160, 1000)
        activity.window.setLayout(popupWidth, Constraints.LayoutParams.WRAP_CONTENT)
    }

    fun getWatchedVideos(context: Context): String {
        val prefs = context.getSharedPreferences("carin_prefs", Context.MODE_PRIVATE)
        return prefs.getString("VideosWatched", "") ?: ""
    }

    fun markVideoWatched(context: Context, code: String) {
        val prefs = context.getSharedPreferences("carin_prefs", Context.MODE_PRIVATE)
        val watched = prefs.getString("VideosWatched", "") ?: ""
        if (!watched.contains(",$code")) {
            prefs.edit().putString("VideosWatched", "$watched,$code").apply()
        }
    }

    fun <T> MutableList<T>.addAllIfNotExist(elements: Collection<T>) {
        for (element in elements) {
            if (!this.contains(element)) {
                this.add(element)
            }
        }
    }

}
