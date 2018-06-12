/*
 * Created by Francesco Narese on 11/06/18 14:15
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 14:15
 */

package com.lifesensegroup.carin.model

import io.realm.RealmObject
import java.util.*

class Drink  (
    var type: String,
    var quantity: Int,
    var date: Date,
    var cycle: Cycle,
    var cycleDay: Int
) : RealmObject()