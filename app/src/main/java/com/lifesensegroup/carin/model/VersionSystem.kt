package com.lifesensegroup.carin.model

import io.realm.RealmObject

data class VersionSystem(var appVersionCode: Int = 0, var sensorFWVersion: Int = 0, var appVersionName: String? = null): RealmObject()