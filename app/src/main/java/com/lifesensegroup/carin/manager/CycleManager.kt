/*
 * Created by Francesco Narese on 13/06/18 11:04
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 13/06/18 11:04
 */

package com.lifesensegroup.carin.manager

import android.util.Log
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.util.DBEntryType
import com.vicpin.krealmextensions.executeTransaction
import io.realm.Sort
import java.util.*

class CycleManager {

    init {
        instance = this
    }

    companion object {
        lateinit var instance: CycleManager
        var logdata: String = "CycleManager"

        const val DAYS_PER_CYCLE = 1
        const val MILLIS_IN_CYCLE = 1000 * 60 * 60 * 24 * DAYS_PER_CYCLE
    }

    fun finishCurrentCycle() {
        DBManager.instance.addDryToLastLeak(Date())
        val lastCycle = DBManager.instance.getLastCycle() ?: return
        executeTransaction {
            lastCycle.isFinished = true
        }
        DBManager.instance.createDBEntry(DBEntryType.MeasuringDayFinished, lastCycle.number!!, lastCycle.endDate!!, "")
        DBManager.instance.createDBEntry(DBEntryType.Progress, DBManager.instance.getProgressForLastCycle(), Date(), "After Day ${lastCycle.number!!}")
    }

    //check is Mesausring
    fun isMeasuring(): Boolean {
        Log.e(logdata, "isMeasuring:Last " + DBManager.instance.getLastCycle()!!.number)
        Log.e(logdata, "isMeasuring: " + DBManager.instance.getLastCycle()!!.isFinished)
        val lastCycle = DBManager.instance.getLastCycle() ?: return false //get the last cycle raw
        Log.e(logdata, "isMeasuring:=: " + lastCycle.isFinished) //check the last cycle isfinished value
        return !lastCycle.isFinished
    }

    //check is Mesausring
    fun isMeasuringFinished(): Int? {
        Log.e(logdata, "isMeasuring:Last " + DBManager.instance.getLastCycle()!!.number)
        Log.e(logdata, "isMeasuring: " + DBManager.instance.getLastCycle()!!.isFinished)
        val lastCycle = DBManager.instance.getLastCycle()  //get the last cycle raw
        Log.e(logdata, "isMeasuring:=: " + lastCycle!!.isFinished) //check the last cycle isfinished value
        if (lastCycle.isFinished) {
            return lastCycle.number
        }
        return 0
    }

    fun finishCyclesIfNeeded() {
        val cycles = DBManager.instance.getCycles(Sort.DESCENDING) //get list of all cycles
        val now = Date()
        //saving data
        executeTransaction {
            for (cycle in cycles) {
                if (now > cycle.endDate) { //if current date is greater then cycle end date then that cycle is finished.
                    cycle.isFinished = true
                }
            }
        }
    }

    fun getCycleDayFrom(date: Date, cycle: Cycle): Int {
        val cycleDays = cycle.getDays()
        for ((index, day) in cycleDays.withIndex()) {
            if (date >= day.start && date <= day.end) {
                return index
            }
        }
        return 0
    }

}