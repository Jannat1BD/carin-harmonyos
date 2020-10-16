/*
 * Created by Francesco Narese on 13/06/18 11:04
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 13/06/18 11:04
 */

package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.enumeration.MeasuringState
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.util.Testing
import com.vicpin.krealmextensions.save
import io.realm.Sort
import org.joda.time.Days
import org.joda.time.LocalDate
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

    fun isMeasuring() : Boolean {
        return DBManager.instance.getLastCycle()?.let { cycle ->
            !cycle.isFinished
        } ?: false
    }

    fun stopCycleForSensor() {
        SensorManager.getInstance().sendStopCycle()
        SensorManager.getInstance().sendClearFlash()
    }

    fun finishCyclesIfNeeded() {
        val cycles = DBManager.instance.getCycles(Sort.DESCENDING)
        val now = Date()
        for (cycle in cycles){
            if (now.time > cycle.getEndDate()!!.time && !cycle.isFinished){
                finishCycle(cycle)

                DBManager.instance.createDBEntry(DBEntryType.MeasuringDayFinished, cycle.number!!, cycle.getEndDate()!!, "")
                DBManager.instance.createDBEntry(DBEntryType.Progress, cycle.getProgress(), cycle.getEndDate()!!, "After Day ${cycle.number}")
            }
        }
    }

    fun finishCyclesCarinMiniAndPro(){
        val cycles = DBManager.instance.getCycles(Sort.DESCENDING)
        val now = Date()
        for (cycle in cycles){
            if (  !cycle.isFinished){
                finishCycle(cycle)

                DBManager.instance.createDBEntry(DBEntryType.MeasuringDayFinished, cycle.number!!, cycle.getEndDate()!!, "")
                DBManager.instance.createDBEntry(DBEntryType.Progress, cycle.getProgress(), cycle.getEndDate()!!, "After Day ${cycle.number}")
            }
        }
    }

//    fun finishLeaksIfNeeded() {
//        DBManager.instance.getCycles(Sort.ASCENDING).map { cycle ->
//            val leaks = DBManager.instance.getLeaksForCycle(cycle)
//            DBManager.instance.getLeaksForCycle(cycle).mapIndexed {index, leak -> {
//                leak.takeIf { it.endDate == null }?.let {
//                    if (index == leaks.count()-1) { // if it's last leak of cycle
//                        it.endDate = cycle.getEndDate()
//                        it.save()
//                    } else { // if it's not the last leak of cycle
//                        val nextLeak = leaks[index+1]
//                        it.endDate = nextLeak.startDate
//                        it.save()
//                    }
//                }
//            }}
//        }
//    }

//    private fun finishLeaksIfNeededForCycle(cycle: Cycle) {
//        val leaks = DBManager.instance.getLeaksForCycle(cycle)
//        leaks.mapIndexed {index, leak -> {
//            leak.takeIf { it.endDate == null }?.let {
//                if (index == leaks.count()-1) { // if it's last leak of cycle
//                    it.endDate = cycle.getEndDate()
//                    it.save()
//                } else { // if it's not the last leak of cycle
//                    val nextLeak = leaks[index+1]
//                    it.endDate = nextLeak.startDate
//                    it.save()
//                }
//            }
//        }}
//    }

    private fun finishCycle(cycle: Cycle) {
        cycle.isFinished = true
        cycle.save()
        //finishLeaksIfNeededForCycle(cycle)
        //SensorManagerExternals.finishLastLeakIfNeeded(cycle.getEndDate()!!, true)
    }

    fun getMeasuringState() : MeasuringState {
        if (Testing.FAB_UNLOCKED) {
            return MeasuringState.ShouldMeasure
        }

        if (isMeasuring()) {
            return MeasuringState.Measuring
        }
        DBManager.instance.getCycles(Sort.ASCENDING).findLast { it.isFinished }?.let { cycle ->
            if (Days.daysBetween(LocalDate(cycle.startDate!!), LocalDate(Date())).days < 7) {
                return MeasuringState.ShouldNotMeasure
            }
        }
        return MeasuringState.ShouldMeasure
    }
}