/*
 * Created by Francesco Narese on 11/06/18 14:21
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 14:21
 */

package com.lifesensegroup.carin.model

import io.realm.RealmObject
import java.util.*

open class LeakKotlin : RealmObject() {

    var activity: Int? = null
    var droplet: Boolean? = null
    var date: Date? = null
    var cycle: Cycle? = null
    var cycleDay: Int? = null
    // TODO millis?? do we need them?
}