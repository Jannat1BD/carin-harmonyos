/*
 * Created by Francesco Narese on 11/06/18 14:15
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 14:15
 */

package com.lifesensegroup.carin.model

import io.realm.RealmObject
import java.util.*

open class Drink  (
    var type: String? = null,
    var quantity: Int? = null,
    var date: Date? = null,
    var cycle: Cycle? = null,
    var cycleDay: Int? = null
) : RealmObject()