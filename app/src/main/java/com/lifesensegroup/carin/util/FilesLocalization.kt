package com.lifesensegroup.carin.util

import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.model.App
import java.util.*

object FilesLocalization {
    private val supportedNotificationsLanguages = listOf("en", "fr", "it", "ja", "nl", "sv", "zh-TW")
    private val supportedStandardExercisesLanguages = listOf("en", "it", "ja", "nl", "sv", "zh-TW")
    private val supportedPersonalizedExercisesLanguages = listOf("en", "it", "ja", "sv", "zh-TW")
    private val supportedTutorialsLanguages = listOf("en", "it", "ja", "nl", "zh-TW")

    //private val language = Locale.getDefault().country
    private val language = App.context().resources.getString(R.string.assets_prefix)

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