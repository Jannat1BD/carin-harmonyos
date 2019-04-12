/*
 * Created by Francesco Narese on 02/07/18 15:05
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 02/07/18 15:05
 */

package com.lifesensegroup.carin.enumeration

import java.util.*

object Setting {

    enum class IntType(val value: String, val default: Int) {
        ExpectedEvent("expectedEvent",1),
        LastCycleNumber("lastCycleNumber", 0),
        NotificationFilter("notificationFilter", 2),
        LastSavedAppBuild("lastSavedAppBuild", 0),
        FavouriteLiquidVolumeUnit("favouriteLiquidVolumeUnit", 0),
        SensorFirmwareVersion("sensorFirmwareVersion", 0),
        SensorFWUpdateRetries("sensorFWupdateRetries", 0),
        /////
        SETTINGS_VERSION("settingsVersion", 0)
    }

    enum class StringType(val value: String, val default: String){
        SensorName("sensorName", ""),
        SensorAddress("sensorAddress", ""),
        Email("email", ""),
        Name("name", ""),
        UUID("uuid", ""),
        DailyNotificationsJsonUri("dailyNotificationsJsonUri", ""),
        MeasureDayNotificationsJsonUri("measureDayNotificationsJsonUri", ""),
        ExercisesStandardJsonUri("exercisesStandardJsonUri", ""),
        ExercisesPersonalizedJsonUri("exercisesPersonalizedJsonUri", ""),
        TutorialsJsonUri("tutorialsJsonUri", "")
    }

    enum class BooleanType(val value: String, val default: Boolean){
        IsBuildingLeak("isBuildingLeak", false),
        IsBuildingDry("isBuildingDry", false),
        IsExpectingDry("isExpectingDry", false),
        IsFirstUse("isFirstUse", true),
        HasDoneLogin("hasDoneLogin", false),
        HasEverMeasured("hasEverMeasured", false),
        HasDoneFirstConfiguration("hasDoneFirstConfiguration",false),
        DidSendAppInstalledDBEntry("didSendAppInstalledDBEntry",false)
    }

    enum class DateType(val value: String, val default: Date?){
        LastTimeDidSendLogs("lastTimeDidSendLogs", null)
    }
}