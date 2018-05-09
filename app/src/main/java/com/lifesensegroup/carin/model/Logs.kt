package com.lifesensegroup.carin.model

import io.realm.RealmObject

data class Logs(var type: String, var date: String, var extraInfo: String, var value: Int): RealmObject()