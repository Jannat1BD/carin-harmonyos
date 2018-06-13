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

class CycleManagerKotlin {

    init {
        instance = this
    }

    companion object {
        lateinit var instance: CycleManagerKotlin

        const val DAYS_PER_CYCLE = 1
    }

    fun finishCurrentCycle(){
        val realm = Realm.getDefaultInstance()
        DBManagerKotlin.instance.addDryToLastLeak(Date())
        val lastCycle = DBManagerKotlin.instance.getLastCycle() ?: return
        realm.beginTransaction()
        lastCycle.finished = true
        realm.commitTransaction()
        realm.close()
    }

    fun isMeasuring() : Boolean {
        val lastCycle = DBManagerKotlin.instance.getLastCycle() ?: return false
        return lastCycle.finished
    }

    fun finishCyclesIfNeeded(){
        val realm = Realm.getDefaultInstance()
        val cycles = DBManagerKotlin.instance.getCycles(false)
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