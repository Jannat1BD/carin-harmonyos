/*
 * Created by Francesco Narese on 11/06/18 09:40
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 09:40
 */

package com.lifesensegroup.carin.model

import com.lifesensegroup.carin.manager.CycleManager
import io.realm.RealmList
import io.realm.RealmObject
import io.realm.annotations.PrimaryKey
import java.util.*

open class Cycle (
        @PrimaryKey var number: Int,
        var startDate: Date
        ) : RealmObject() {
    var dropletWetTime = 0
    var trickleWetTime = 0
    var progress = 0
    var finished = false
    var endDate = getEndDate(startDate)

    var drinks = RealmList<Drink>()
    var leaks = RealmList<Leak>()

    private fun getEndDate(startDate: Date) : Date {
        val date = Calendar.getInstance()
        date.time = startDate
        date.add(Calendar.DATE, CycleManager.getInstance().daysPerCycle)
        return date.time
    }
}