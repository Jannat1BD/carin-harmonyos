/*
 * Created by Francesco Narese on 27/06/18 09:36
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 27/06/18 09:36
 */

package com.lifesensegroup.carin.util

import java.util.*

enum class SettingType(val value: String, val type: Class<out Any>, val default: Any?) {
    IsBuildingLeak("isBuildingLeak", Boolean::class.java, false),
    IsBuildingDry("isBuildingDry", Boolean::class.java, false),
    IsExpectingDry("isExpectingDry", Boolean::class.java, false),
    ExpectedEvent("expectedEvent", Int::class.java, 1),
    SensorName("sensorName", String::class.java, ""),
    SensorAddress("sensorAddress", String::class.java, ""),
    LastCycleNumber("lastCycleNumber", Int::class.java, 0),
    NotificationFilter("notificationFilter", Int::class.java, 2),
    Email("email", String::class.java, ""),
    Name("name", String::class.java, ""),
    IsFirstUse("isFirstUse", Boolean::class.java, true),
    HasEverMeasured("hasEverMeasured", Boolean::class.java, false),
    HasDoneFirstConfiguration("hasDoneFirstConfiguration", Boolean::class.java, false),
    UUID("uuid", String::class.java, ""),
    LastTimeDidSendLogs("lastTimeDidSendLogs", Date::class.java, null),
    DidSendAppInstalledDBEntry("didSendAppInstalledDBEntry", Boolean::class.java, false),
    LastSavedAppBuild("lastSavedAppBuild", Int::class.java, 0),
    FavouriteLiquidVolumeUnit("favouriteLiquidVolumeUnit", Int::class.java, 0),
    /////
    SETTINGS_VERSION("settingsVersion", Int::class.java, 0)
}