/*
 * Created by Francesco Narese on 11/06/18 09:40
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 09:40
 */

package com.lifesensegroup.carin.model

import com.lifesensegroup.carin.manager.CycleManager
import com.lifesensegroup.carin.util.Utils
import com.vicpin.krealmextensions.query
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

    var wetTime: Int = 0
    var progress = 0
    var isFinished = false
    var endDate: Date? = null
    var drinks = RealmList<Drink>()
    var leaks = RealmList<Leak>()
    //var drinks = mutableListOf<Drink>()
    //var leaks = mutableListOf<Leak>()

    init {
        endDate = startDate?.let {
            getEndDate(it)
        }
    }

    private fun getEndDate(startDate: Date) : Date {
        return Date(startDate.time + Utils.MILLIS_IN_A_DAY*CycleManager.DAYS_PER_CYCLE)
    }

    /*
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
    }*/

    fun add(drink: Drink) {
        drinks.add(drink)
    }

    fun add(leak: Leak) {
        leaks.add(leak)
    }

    /*
    fun getDrinks() : List<Drink> {
        return Drink().query { equalTo("cycleNumber", number) }.sortedBy { it.date }
    }

    fun getLeaks() : List<Leak> {
        return Leak().query { equalTo("cycleNumber", number) }.sortedBy { it.startDate }
    }*/
}