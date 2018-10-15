/*
 * Created by Francesco Narese on 13/06/18 11:04
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 13/06/18 11:04
 */

package com.lifesensegroup.carin.manager

import android.util.Log
import com.lifesensegroup.carin.model.Cycle
<<<<<<< HEAD

import com.lifesensegroup.carin.util.DBEntryType
import com.vicpin.krealmextensions.save

=======
<<<<<<< HEAD
import com.lifesensegroup.carin.util.DBEntryType
import com.vicpin.krealmextensions.executeTransaction
=======
import com.lifesensegroup.carin.enumeration.DBEntryType
import com.vicpin.krealmextensions.save
>>>>>>> 6aa85bebee2eda9fe401e6851a7857d54b620465
>>>>>>> b84cb22786f6030e7d1c799f981c4af44f88789d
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
        lastCycle.isFinished = true
        lastCycle.save()
        DBManager.instance.createDBEntry(DBEntryType.MeasuringDayFinished, lastCycle.number!!, lastCycle.endDate!!, "")
        DBManager.instance.createDBEntry(DBEntryType.Progress, DBManager.instance.getProgressForLastCycle(), Date(), "After Day ${lastCycle.number!!}")

        SensorManager.getInstance().SendStopCycle(lastCycle.number!!)
        SensorManager.getInstance().SendClrFlash()
    }

<<<<<<< HEAD
<<<<<<< HEAD

=======
<<<<<<< HEAD
    //check is Measuring
    fun isMeasuring(): Boolean {
        val lastCycle = DBManager.instance.getLastCycle() ?: return false //get the last cycle raw
        return !lastCycle.isFinished
=======
>>>>>>> b84cb22786f6030e7d1c799f981c4af44f88789d
=======
    fun getCurrentTimeInCycle() : Int
    {
        DBManager.instance.getLastCycle()?.let { cycle ->
            return ((Date().time - cycle.startDate!!.time)/1000).toInt()
        } ?: return 0

    }
>>>>>>> master
    fun isMeasuring() : Boolean {
        return DBManager.instance.getLastCycle()?.let { cycle ->
            !cycle.isFinished
        } ?: false
<<<<<<< HEAD

=======
>>>>>>> 6aa85bebee2eda9fe401e6851a7857d54b620465
>>>>>>> b84cb22786f6030e7d1c799f981c4af44f88789d
    }


    fun finishCyclesIfNeeded() {
        val cycles = DBManager.instance.getCycles(Sort.DESCENDING) //get list of all cycles
        val now = Date()
<<<<<<< HEAD

=======
<<<<<<< HEAD
        //saving data
        executeTransaction {
            for (cycle in cycles) {
                if (now > cycle.endDate) { //if current date is greater then cycle end date then that cycle is finished.
                    cycle.isFinished = true
                }
=======
>>>>>>> b84cb22786f6030e7d1c799f981c4af44f88789d
        for (cycle in cycles){
            if (now.time > cycle.endDate!!.time){
                cycle.isFinished = true
                cycle.save()
<<<<<<< HEAD

=======
>>>>>>> 6aa85bebee2eda9fe401e6851a7857d54b620465
>>>>>>> b84cb22786f6030e7d1c799f981c4af44f88789d
            }
        }
    }

<<<<<<< HEAD
    fun getCycleDayFrom(date: Date, cycle: Cycle): Int {
=======
    fun getCycleDayFrom(date: Date, cycle: Cycle) : Int
    {
>>>>>>> master
        val cycleDays = cycle.getDays()
        for ((index, day) in cycleDays.withIndex()) {
            if (date >= day.start && date <= day.end) {
                return index
            }
        }
        return 0
    }
}