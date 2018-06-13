/*
 * Created by Francesco Narese on 11/06/18 09:40
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 09:40
 */

package com.lifesensegroup.carin.model

import com.lifesensegroup.carin.manager.CycleManager
import com.lifesensegroup.carin.manager.CycleManagerKotlin
import com.lifesensegroup.carin.util.Utils
import io.realm.RealmList
import io.realm.RealmObject
import io.realm.annotations.PrimaryKey
import java.util.*
import kotlin.collections.ArrayList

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

    fun getDays() : List<Utils.DateInterval> {
        val days = ArrayList<Utils.DateInterval>()
        for (day in 0..CycleManagerKotlin.DAYS_PER_CYCLE){
            var startDate = this.startDate.time
            startDate += Utils.MILLIS_IN_A_DAY*day
            var endDate = this.startDate.time
            endDate += Utils.MILLIS_IN_A_DAY
            days.add(Utils.DateInterval(Date(startDate), Date(endDate)))
        }
        return days
    }
}