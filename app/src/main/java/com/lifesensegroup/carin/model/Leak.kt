/*
 * Created by Francesco Narese on 11/06/18 14:21
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 14:21
 */

package com.lifesensegroup.carin.model

import io.realm.RealmObject
import java.util.*

open class Leak  (
    var activity: Int,
    var droplet: Boolean = true,
    var cycle: Cycle,
    var cycleDay: Int,
    var startDate: Date
) : RealmObject() {
    var endDate: Date? = null
}