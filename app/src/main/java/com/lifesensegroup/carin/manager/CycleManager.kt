/*
 * Created by Francesco Narese on 13/06/18 11:04
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 13/06/18 11:04
 */

package com.lifesensegroup.carin.manager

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

        const val DAYS_PER_CYCLE = 1
        const val MILLIS_IN_CYCLE = 1000 * 60 * 60 * 24 * DAYS_PER_CYCLE
    }

    fun finishCurrentCycle(){
        DBManager.instance.addDryToLastLeak(Date())
        val lastCycle = DBManager.instance.getLastCycle() ?: return
        executeTransaction {
            lastCycle.isFinished = true
        }
        DBManager.instance.createDBEntry(DBEntryType.MeasuringDayFinished, lastCycle.number!!, lastCycle.endDate!!, "")
        DBManager.instance.createDBEntry(DBEntryType.Progress, DBManager.instance.getProgressForLastCycle(), Date(), "After Day ${lastCycle.number!!}")

        SensorManager.getInstance().SendStopCycle(lastCycle.number!!)
        SensorManager.getInstance().SendClrFlash()
    }

    fun getCurrentTimeInCycle() : Int
    {
        DBManager.instance.getLastCycle()?.let { cycle ->
            return ((Date().time - cycle.startDate!!.time)/1000).toInt()
        } ?: return 0

    }
    fun isMeasuring() : Boolean {
        val lastCycle = DBManager.instance.getLastCycle() ?: return false
        return !lastCycle.isFinished
    }

    fun finishCyclesIfNeeded(){
        val cycles = DBManager.instance.getCycles(Sort.DESCENDING)
        val now = Date()
        executeTransaction {
            for (cycle in cycles){
                if (now > cycle.endDate){
                    cycle.isFinished = true
                }
            }
        }
    }

    fun getCycleDayFrom(date: Date, cycle: Cycle) : Int {
        val cycleDays = cycle.getDays()
        for ((index, day) in cycleDays.withIndex()){
            if (date >= day.start && date <= day.end){
                return index
            }
        }
        return 0
    }

}