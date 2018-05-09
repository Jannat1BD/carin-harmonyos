package com.lifesensegroup.carin.model

import io.realm.RealmObject

class DataTransfer: RealmObject() {

    private var date: String? = null
    private var logs: String? = null

    fun getLogs(): String? {
        return logs
    }

    fun setLogs(logs: String) {
        this.logs = logs
    }

    fun getDate(): String? {
        return date
    }

    fun setDate(date: String) {
        this.date = date
    }
}