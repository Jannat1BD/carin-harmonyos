/*
 * Created by Francesco Narese on 13/06/18 11:04
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 13/06/18 11:04
 */

package com.lifesensegroup.carin.manager

import android.util.Log
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.enumeration.MeasuringState
import com.lifesensegroup.carin.util.Utils
import com.vicpin.krealmextensions.save
import io.realm.Sort
import org.joda.time.Days
import org.joda.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.*

class CycleManager {

    /**
     * FAB UNLOCKED to freely create cycles without waiting for their end
     */
    private val FAB_UNLOCKED = false

    init {
        instance = this
    }

    companion object {
        lateinit var instance: CycleManager

        const val DAYS_PER_CYCLE = 1
        const val MAX_MEASURING_DAYS = 7
        const val MILLIS_IN_CYCLE = 1000 * 60 * 60 * 24 * DAYS_PER_CYCLE
    }

    fun finishCurrentCycle(){
        DBManager.instance.finishLastLeak(Date(), true)
        val lastCycle = DBManager.instance.getLastCycle() ?: return
        lastCycle.isFinished = true
        lastCycle.save()
        DBManager.instance.createDBEntry(DBEntryType.MeasuringDayFinished, lastCycle.number!!, lastCycle.endDate!!, "")
        DBManager.instance.createDBEntry(DBEntryType.Progress, DBManager.instance.getProgressForLastCycle(), Date(), "After Day ${lastCycle.number!!}")

        SensorManager.getInstance().sendStopCycle(lastCycle.number!!)
        SensorManager.getInstance().sendClearFlash()
    }

    fun getCurrentTimeInCycle() : Int {
        DBManager.instance.getLastCycle()?.let { cycle ->
            return ((Date().time - cycle.startDate!!.time)/1000).toInt()
        } ?: return 0

    }
    fun isMeasuring() : Boolean {
        return DBManager.instance.getLastCycle()?.let { cycle ->
            !cycle.isFinished
        } ?: false
    }

    fun finishCyclesIfNeeded() {
        val cycles = DBManager.instance.getCycles(Sort.DESCENDING)
        val now = Date()
        for (cycle in cycles){
            if (now.time > cycle.endDate!!.time){
                cycle.isFinished = true
                cycle.save()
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

    fun getMeasuringState() : MeasuringState {
        if (FAB_UNLOCKED) {
            return MeasuringState.ShouldMeasure
        }

        if (isMeasuring()) {
            return MeasuringState.Measuring
        }
        DBManager.instance.getCycles(Sort.ASCENDING).findLast { it.isFinished }?.let { cycle ->
            if (Days.daysBetween(LocalDate(Date()), LocalDate(cycle.startDate!!)).days < 7) { // todo check if it really works
                return MeasuringState.ShouldNotMeasure
            }
        }
        return MeasuringState.ShouldMeasure
    }
}