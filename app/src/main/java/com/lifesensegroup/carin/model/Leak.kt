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
    var activity: Int? = null,
    var isDroplet: Boolean = true,
    var cycle: Cycle? = null,
    var cycleDay: Int? = null,
    var startDate: Date? = null
) : RealmObject() {
    var endDate: Date? = null
}