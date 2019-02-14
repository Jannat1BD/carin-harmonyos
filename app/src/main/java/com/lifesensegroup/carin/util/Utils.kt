package com.lifesensegroup.carin.util

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.support.constraint.Constraints
import android.support.v4.app.ActivityCompat
import android.support.v4.app.Fragment
import android.support.v4.content.ContextCompat
import android.support.v7.app.AlertDialog
import android.util.DisplayMetrics
import android.view.View
import android.view.inputmethod.InputMethodManager
import com.lifesensegroup.carin.BuildConfig
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.DBEntryType

import com.lifesensegroup.carin.enumeration.Question
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.*
import com.lifesensegroup.carin.model.App
import com.lifesensegroup.carin.view.PairNewSensor
import io.realm.DynamicRealm
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.nio.charset.Charset
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

object Utils {

    const val REQUEST_COARSE_LOCATION_PERMISSIONS = 1
    const val REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSIONS = 2

    val dateFormatYMD = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val dateFormatYMDhms = SimpleDateFormat("yyyy-MM-dd-HHmmss", Locale.getDefault())
    val dateFormatYMDhm = SimpleDateFormat("yyyy-MM-dd-HHmm", Locale.getDefault())
    val dateFormatYMDhmz = SimpleDateFormat("yyyy-MM-dd'T'HH:mmZZZZZ", Locale.getDefault())
    val sensorDateFormatHMS = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    val csvDateFormatYMD = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
    val csvHourFormatHM = SimpleDateFormat("HH:mm", Locale.getDefault())

    private const val mlFlOzUSConversion: Double = 29.5735295625
    private const val mlFlOzIUConversion: Double = 28.4130625

    const val MILLIS_IN_A_SECOND: Long = 1000
    const val MILLIS_IN_A_MINUTE: Long = 1000 * 60
    const val MILLIS_IN_A_HOUR: Long = 1000 * 60 * 60
    const val MILLIS_IN_A_DAY: Long = 1000 * 60 * 60 * 24
    const val MILLIS_IN_A_YEAR: Long = 1000L * 60 * 60 * 24 * 365

    data class DateInterval(val start: Date, val end: Date)

    enum class WeightUnit {
        Kg, Lbs
    }

    enum class LiquidVolumeUnit {
        Ml, FlOzUS, FlOzIU
    }

    fun askForAccessCoarseLocationPermission(activity: Activity) {
        if (ContextCompat.checkSelfPermission(activity.baseContext, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED)
        {
            val dialog = AlertDialog.Builder(activity)
                    .setMessage(activity.resources.getText(R.string.access_coarse_location_permission_reason))
                    .setPositiveButton(App.context().resources.getText(R.string.got_it)) { _ , _ ->
                        ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION), REQUEST_COARSE_LOCATION_PERMISSIONS)
                    }.show()
            dialog.customized()
        }
    }

    fun askForWriteExternalStoragePermission(activity: Activity) {
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED)
        {
            val dialog = AlertDialog.Builder(activity)
                    .setMessage(activity.resources.getText(R.string.write_external_storage_permission_reason))
                    .setPositiveButton(App.context().resources.getText(R.string.got_it)) { _,_ ->
                        ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSIONS)
                    }
                    .show()
            dialog.customized()
        }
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
        return try {
            dateFormat.parse(string)
        } catch (e : ParseException){
            e.printStackTrace()
            null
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

    fun elapsedDaysBetweenDate(minimumDays: Int, dateBefore: Date, dateAfter: Date) : Boolean {
        val dateDifference = dateAfter.time - dateBefore.time
        val minimumTimeDifference = minimumDays * Utils.MILLIS_IN_A_DAY
        return (dateDifference >= minimumTimeDifference)
    }

    fun checkIfAppFirstTimeInstalled() : Boolean {
        val appFirstTimeInstalled = !(SettingsManager.instance.get(Setting.BooleanType.DidSendAppInstalledDBEntry))
        if(appFirstTimeInstalled){
            SettingsManager.instance.set(Setting.IntType.LastSavedAppBuild, BuildConfig.VERSION_CODE)
            DBManager.instance.createDBEntry(DBEntryType.AppInstalled, SettingsManager.instance.get(Setting.IntType.LastSavedAppBuild), Date(), "android_" + BuildConfig.VERSION_NAME)
            SettingsManager.instance.set(Setting.BooleanType.DidSendAppInstalledDBEntry, true)
        }
        return appFirstTimeInstalled
    }

    fun checkIfAppUpdated(){
        val lastSavedAppBuild = SettingsManager.instance.get(Setting.IntType.LastSavedAppBuild)
        val currentAppBuild = BuildConfig.VERSION_CODE
        if(currentAppBuild > lastSavedAppBuild){
            DBManager.instance.createDBEntry(DBEntryType.AppUpdated, currentAppBuild, Date(), "android_" + BuildConfig.VERSION_NAME)
            SettingsManager.instance.set(Setting.IntType.LastSavedAppBuild, currentAppBuild)
        }
    }

    fun getYearsBetween(dateBefore: Date, dateAfter: Date) : Int {
        val timeDifference: Long = dateAfter.time - dateBefore.time
        val years: Long = timeDifference / MILLIS_IN_A_YEAR
        return years.toInt()
    }

    fun hideKeyboard(view: View){
        val inputMethodManager = App.context().getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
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
            val inputStream = App.context().assets.open(uri)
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

    fun getNextIdFor(className: String, realm: DynamicRealm) : Long {
        val realmObjects = realm.where(className).isNotNull("id").findAll()
        return (realmObjects.count() + 1).toLong()
    }

    fun getCycleEndDate(startDate: Date) : Date {
        return Date(startDate.time + Utils.MILLIS_IN_A_DAY* CycleManager.DAYS_PER_CYCLE)
    }

    fun getMillisFromDateStringHMS(dateString: String) : Long {
        var millis: Long = 0
        val dateComponents = dateString.split(":")
        millis += dateComponents[0].toInt() * MILLIS_IN_A_HOUR
        millis += dateComponents[1].toInt() * MILLIS_IN_A_MINUTE
        millis += dateComponents[2].toInt() * MILLIS_IN_A_SECOND
        return millis
    }

    fun createUUIDIfNecessary(){
        if (SettingsManager.instance.get(Setting.StringType.UUID) == ""){
            SettingsManager.instance.set(Setting.StringType.UUID, UUID.randomUUID().toString().toUpperCase())
        }
    }

    fun getUnansweredQuestions() : List<Question> {
        val questions = mutableListOf<Question>()
        for (question in Question.values()){
            val answered = SettingsManager.instance.get(question)
            if (!answered) {
                questions.add(question)
            }
        }
        return questions
    }

    fun getUnansweredQuestionsFragments() : List<Fragment> {
        val questionsFragments = mutableListOf<Fragment>()
        for (question in getUnansweredQuestions()){
            questionsFragments.add(question.getFragment())
        }
        return questionsFragments
    }

    fun sharedPreferencesFileDoesExist() : Boolean {
        val file = File(App.context().applicationInfo.dataDir + "/shared_prefs/" + App.context().packageName + "_preferences.xml")
        return file.exists()
    }

    object FilesLocalization {
        private val supportedNotificationsLanguages = listOf("en", "fr", "ja", "nl", "sv")
        private val supportedStandardExercisesLanguages = listOf("en", "ja", "nl", "sv")
        private val supportedPersonalizedExercisesLanguages = listOf("en", "ja", "sv")
        private val supportedTutorialsLanguages = listOf("en", "ja", "nl")

        val language = Locale.getDefault().language

        private fun setLocalizedDailyNotifications() {
            SettingsManager.instance.set(Setting.StringType.DailyNotificationsJsonUri,
                if (supportedNotificationsLanguages.contains(language)) {
                    "${language}_daily_notifications.json"
                } else {
                    "en_daily_notifications.json"
                })
        }

        private fun setLocalizedMeasureDayNotifications() {
            SettingsManager.instance.set(Setting.StringType.MeasureDayNotificationsJsonUri,
                if (supportedNotificationsLanguages.contains(language)) {
                    "${language}_measure_day_notifications.json"
                } else {
                    "en_measure_day_notifications.json"
                })
        }

        private fun setLocalizedExercisesStandard() {
            SettingsManager.instance.set(Setting.StringType.ExercisesStandardJsonUri,
                if (supportedStandardExercisesLanguages.contains(language)){
                    "${language}_standard_exercises.json"
                } else {
                    "en_standard_exercises.json"
                })
        }

        private fun setLocalizedExercisesPersonalized() {
            SettingsManager.instance.set(Setting.StringType.ExercisesPersonalizedJsonUri,
                if(supportedPersonalizedExercisesLanguages.contains(language)){
                    "${language}_personalized_exercises.json"
                } else {
                    "en_personalized_exercises.json"
                })
        }

        fun setLocalizedTutorials() {
            SettingsManager.instance.set(Setting.StringType.TutorialsJsonUri,
                if (supportedTutorialsLanguages.contains(language)){
                    "${language}_video_tutorials.json"
                } else {
                    "en_video_tutorials.json"
                })
        }

        fun setAllLocalizedFiles(){
            setLocalizedDailyNotifications()
            setLocalizedMeasureDayNotifications()
            setLocalizedExercisesStandard()
            setLocalizedExercisesPersonalized()
            setLocalizedTutorials()
        }
    }

    fun setPopupDimensions(activity: Activity){
        val dm = DisplayMetrics()
        activity.windowManager.defaultDisplay.getMetrics(dm)
        val windowWidth = dm.widthPixels
        val popupWidth = {
            val maxWidth = 1000
            val minHorizontalMargin = 80*2
            if (windowWidth-minHorizontalMargin < maxWidth)
                windowWidth-minHorizontalMargin
            else maxWidth
        }
        activity.window.setLayout(popupWidth.invoke(), Constraints.LayoutParams.WRAP_CONTENT)
    }

    fun setCompactPopupDimensions(activity: Activity){
        activity.window.setLayout(Constraints.LayoutParams.WRAP_CONTENT, Constraints.LayoutParams.WRAP_CONTENT)
    }

    fun isConnectedToInternet() : Boolean {
        val cm = App.context().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = cm.activeNetworkInfo
        return (netInfo != null && netInfo.isConnected)
    }

    fun showStartMeasuringDialogOld(activity: Activity) {
        AlertDialog.Builder(activity)
                .setMessage(R.string.start_measuring)
                .setPositiveButton(R.string.start){ _,_-> SensorManager.getInstance().startMeasure() }
                .setNegativeButton(R.string.cancel){ dialog,_ -> dialog.dismiss() }
                .setCancelable(false)
                .show()
                .customized()
    }

    fun showStartMeasuringDialogNew(activity: Activity) {
        if (!SettingsManager.instance.get(Setting.StringType.SensorName).isBlank()) {
            AlertDialog.Builder(activity)
                    .setTitle(R.string.start_measuring)
                    .setMessage(R.string.start_measuring_details)
                    .setPositiveButton(R.string.start) { _, _ -> SensorManager.getInstance().startMeasure() }
                    .setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
                    .show()
                    .customized()
        } else {
            AlertDialog.Builder(activity)
                    .setTitle(R.string.start_measuring)
                    .setMessage(R.string.start_measuring_no_sensor_details)
                    .setPositiveButton(R.string.pair_and_start) { _,_ ->
                        val i = Intent(activity, PairNewSensor::class.java)
                        i.putExtra(PairNewSensor.EXTRA_SHOULD_CONNECT_AFTER_CLOSING, true)
                        activity.startActivity(i)
                    }
                    .setNegativeButton(R.string.start_without_sensor) { _,_ -> SensorManager.getInstance().startMeasure() }
                    .setNeutralButton(R.string.cancel) { dialog,_ -> dialog.dismiss() }
                    .show()
                    .customized()
        }
    }

    @Throws(ArrayIndexOutOfBoundsException::class)
    fun getSensorDataKeyFrom(string: String) : String {
        return string.split(":")[0].replace("{", "").replace("\"", "")
    }

    @Throws(ArrayIndexOutOfBoundsException::class)
    fun getSensorDataValueFrom(string: String) : String {
        return string.split(":")[1].replace("}", "").replace("\"", "")
    }

    fun getTimeIntervalHMSfrom(seconds: Long) : String {
        val hh = TimeUnit.SECONDS.toHours(seconds)
        val mm = TimeUnit.SECONDS.toMinutes(seconds - TimeUnit.HOURS.toSeconds(hh))
        val ss = TimeUnit.SECONDS.toSeconds(seconds - TimeUnit.HOURS.toSeconds(hh) - TimeUnit.MINUTES.toSeconds(mm))
        return String.format("%02d:%02d:%02d", hh, mm, ss)
    }
}