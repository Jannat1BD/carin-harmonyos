/*
 * Created by Francesco Narese on 11/06/18 09:40
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 09:40
 */

package com.lifesensegroup.carin.model

import android.support.annotation.Nullable
import com.lifesensegroup.carin.manager.CycleManager
import com.lifesensegroup.carin.util.Utils
import io.realm.RealmList
import io.realm.RealmObject
import io.realm.annotations.PrimaryKey
import io.realm.annotations.RealmClass
import java.util.*
import kotlin.collections.ArrayList

@RealmClass
open class Cycle (
        @PrimaryKey var number: Int? = null,
        var startDate: Date? = null
        ) : RealmObject() {

    var dropletWetTime = 0
    var trickleWetTime = 0
    var progress = 0
    var isFinished = false
    var endDate: Date? = null

    var drinks = RealmList<Drink>()
    var leaks = RealmList<Leak>()

    init {
        endDate = startDate?.apply { getEndDate(this) }
    }

    private fun getEndDate(startDate: Date) : Date {
        val date = Calendar.getInstance()
        date.time = startDate
        date.add(Calendar.DATE, CycleManager.instance.getCycleDayFrom(startDate, this))
        return date.time
    }

    fun getDays() : List<Utils.DateInterval> {
        val days = ArrayList<Utils.DateInterval>()

        startDate?.let {
            for (day in 0..CycleManager.DAYS_PER_CYCLE) {
                var startDate = it.time
                startDate += Utils.MILLIS_IN_A_DAY * day
                var endDate = it.time
                endDate += Utils.MILLIS_IN_A_DAY
                days.add(Utils.DateInterval(Date(startDate), Date(endDate)))
            }
        }
        return days
    }
}