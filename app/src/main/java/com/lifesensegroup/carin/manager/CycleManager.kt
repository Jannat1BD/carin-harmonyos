/*
 * Created by Francesco Narese on 13/06/18 11:04
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 13/06/18 11:04
 */

package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.model.Cycle
import io.realm.Realm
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
        val realm = Realm.getDefaultInstance()
        DBManager.instance.addDryToLastLeak(Date())
        val lastCycle = DBManager.instance.getLastCycle() ?: return
        realm.beginTransaction()
        lastCycle.finished = true
        realm.commitTransaction()
        realm.close()
    }

    fun isMeasuring() : Boolean {
        val lastCycle = DBManager.instance.getLastCycle() ?: return false
        return lastCycle.finished
    }

    fun finishCyclesIfNeeded(){
        val realm = Realm.getDefaultInstance()
        val cycles = DBManager.instance.getCycles(false)
        val now = Date()

        // TODO it can crash because of a bug of the realm, CHECK!
        realm.beginTransaction()
        for (cycle in cycles){
            if (now > cycle.endDate){
                cycle.finished = true
            }
        }
        realm.commitTransaction()
        realm.close()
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