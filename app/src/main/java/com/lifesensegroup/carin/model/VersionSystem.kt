package com.lifesensegroup.carin.model

import io.realm.RealmObject

class VersionSystem: RealmObject() {
    private var appVersionCode: Int = 0
    private var sensorFWVersion: Int = 0
    private var appVersionName: String? = null

    fun getAppVersionCode(): Int {
        return appVersionCode
    }

    fun setAppVersionCode(appVersionCode: Int) {
        this.appVersionCode = appVersionCode
    }

    fun getAppVersionName(): String? {
        return appVersionName
    }

    fun setAppVersionName(appVersionName: String) {
        this.appVersionName = appVersionName
    }

    fun getSensorFWVersion(): Int {
        return sensorFWVersion
    }

    fun setSensorFWVersion(sensorFWVersion: Int) {
        this.sensorFWVersion = sensorFWVersion
    }
}