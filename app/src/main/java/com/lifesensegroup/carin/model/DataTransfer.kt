package com.lifesensegroup.carin.model

import io.realm.RealmObject

data class DataTransfer(var date: String? = null, var logs: String? = null): RealmObject()