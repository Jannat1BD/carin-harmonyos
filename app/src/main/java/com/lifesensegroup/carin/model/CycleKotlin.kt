/*
 * Created by Francesco Narese on 11/06/18 09:40
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 09:40
 */

package com.lifesensegroup.carin.model

import io.realm.RealmList
import io.realm.RealmObject
import io.realm.annotations.PrimaryKey
import java.util.*

open class CycleKotlin (@PrimaryKey var number: Int? = null) : RealmObject() {
    var startDate: Date? = null
    var endDate: Date? = null
    var dropletWetTime: Int? = null
    var trickleWetTime: Int? = null
    var progress: Int? = null
    var finished: Boolean? = null

    var drinks: RealmList<Drink>? = null
    var leaks: RealmList<Leak>? = null
}