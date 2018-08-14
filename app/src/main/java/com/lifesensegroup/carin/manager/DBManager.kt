/*
 * Created by Francesco Narese on 12/06/18 13:38
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 12/06/18 13:38
 */

package com.lifesensegroup.carin.manager

import android.text.format.DateUtils
import android.util.Log
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.*
import com.lifesensegroup.carin.util.Setting
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.DBEntryType
import com.vicpin.krealmextensions.*
import io.realm.Sort
import java.util.*

class DBManager {

    init {
        instance = this
    }

    companion object {
        lateinit var instance: DBManager
        var logdata: String="DBManager"

        fun getWetTimeFor(leak: Leak): Long {
            val minimumLeakDuration: Long = 60 * 1000
            var leakDuration = leak.endDate?.let {
                it.time - leak.startDate!!.time
            } ?: return 0
            if (leakDuration < minimumLeakDuration) {
                leakDuration = minimumLeakDuration
            }
            // I return the seconds
            return leakDuration / 1000
        }
    }

    fun addDrinkToLastCycle(type: String, quantity: Int, date: Date){
        val lastCycle = getLastCycle() ?: return
        Log.e(logdata,"addDrinkToLastCycle: "+SettingsManager.instance.get(Setting.IntType.LastCycleNumber).toString()+"-->>"+CycleManager.instance.getCycleDayFrom(date, lastCycle))
        //CycleManager.instance.getCycleDayFrom(date, lastCycle) (Return last cycle index)
        val drink = Drink(type, quantity, date, SettingsManager.instance.get(Setting.IntType.LastCycleNumber), CycleManager.instance.getCycleDayFrom(date, lastCycle))
        drink.save()
    }

    fun addLeakToLastCycle(startDate: Date, isDroplet: Boolean, activity: Int){
        val lastCycle = getLastCycle() ?: return
        val leak = Leak(activity, isDroplet, SettingsManager.instance.get(Setting.IntType.LastCycleNumber), CycleManager.instance.getCycleDayFrom(startDate, lastCycle), startDate)
        leak.save()
    }

    fun getLastCycle() : Cycle? {
        Log.e(logdata,"getLastCycle: "+Cycle().query { equalTo("number", SettingsManager.instance.get(Setting.IntType.LastCycleNumber)) }
                .takeIf { it.isNotEmpty() }?.first())
        Log.e(logdata,"getLastCycle:=: "+SettingsManager.instance.get(Setting.IntType.LastCycleNumber))
        return Cycle().query { equalTo("number", SettingsManager.instance.get(Setting.IntType.LastCycleNumber)) }
                .takeIf { it.isNotEmpty() }?.first()
    }

    fun getCycles(sort: Sort) : List<Cycle> {
        return Cycle().querySorted("number", sort)
    }

    fun getLastFinishedCycle() : Cycle? {
        return Cycle().querySorted("number", Sort.DESCENDING) { equalTo("isFinished", true) }
                .takeIf { it.isNotEmpty() }?.first()
    }

    fun getFinishedCycles(sort: Sort) : List<Cycle> {
        return Cycle().querySorted("number", sort) { equalTo("isFinished", true) }
    }

    fun getLeaks() : List<Leak> {
        return Leak().queryAll()
    }

    fun getDrinks() : List<Drink> {
        return Drink().queryAll()
    }

    fun getCycle(number: Int) : Cycle? {
        return Cycle().queryFirst { equalTo("number", number) }
    }

    fun createCycle(number: Int, startDate: Date) : Cycle {
        val newCycle = Cycle(number, startDate)
        newCycle.save()

        // When I start a new cycle, I set to finished the previous ones
        // It's needed when the FAB is set to "unlocked" for testing/debugging
        val previousCycles = getPreviousCycles()
        for (cycle in previousCycles){
            cycle.isFinished = true
            cycle.save()
        }

        return newCycle
    }

    fun removeLeaksForCycle(number: Int){
        Leak().delete { equalTo("cycleNumber", number) }
    }

    fun removeDrinksForCycle(number: Int){
        Drink().delete { equalTo("cycleNumber", number) }
    }

    fun removeCycle(number: Int){
        Cycle().delete { equalTo("number", number) }
        removeDrinksForCycle(number)
        removeLeaksForCycle(number)
    }

    fun exportDataToCSV() : String {
        val csv = StringBuilder()

        // Cycles
        csv.append(App.context().resources.getString(R.string.csv_labels_cycles))
        val cycles = getCycles(Sort.ASCENDING)
        for (cycle in cycles){
            val cycleValues = StringBuilder()
                    .append(cycle.number)
                    .append(";")
                    .append(Utils.getStringFromDate(cycle.startDate!!, Utils.csvDateFormatYMD))
                    .append(";")
                    .append(Utils.getStringFromDate(cycle.startDate!!, Utils.csvHourFormatHM))
                    .append(";")
                    .append(Utils.getStringFromDate(cycle.endDate!!, Utils.csvDateFormatYMD))
                    .append(";")
                    .append(cycle.isFinished)
                    .append(";")
                    .append(cycle.getLeaks().count())
                    .append(";")
                    .append(cycle.getDrinks().count())
                    .append("\n")
            csv.append(cycleValues)
        }

        // Leaks
        csv.append("\n\n")
        csv.append(App.context().resources.getString(R.string.csv_labels_leaks))
        val leaks = getLeaks()
        for(leak in leaks){
            var duration = "Unfinished"
            if (leak.endDate != null){
                val wetTime = getWetTimeFor(leak)
                duration = DateUtils.formatElapsedTime(wetTime)
            }
            val leakValues = StringBuilder()
                    .append(leak.id.toString())
                    .append(";")
                    .append(leak.cycleNumber)
                    .append(";")
                    .append(Utils.getStringFromDate(leak.startDate!!, Utils.csvDateFormatYMD))
                    .append(";")
                    .append(Utils.getStringFromDate(leak.startDate!!, Utils.csvHourFormatHM))
                    .append(";")
                    .append(leak.activity)
                    .append(";")
                    .append(if (leak.isDroplet) "droplet" else "trickle")
                    .append(";")
                    .append(duration)
                    .append("\n")
            csv.append(leakValues)
        }

        // Drinks
        csv.append("\n\n")
        csv.append(App.context().resources.getString(R.string.csv_labels_drinks))
        val drinks = getDrinks()
        for (drink in drinks){
            val drinkValues = StringBuilder()
                    .append(drink.id)
                    .append(";")
                    .append(drink.cycleNumber)
                    .append(";")
                    .append(Utils.getStringFromDate(drink.date!!, Utils.csvDateFormatYMD))
                    .append(";")
                    .append(Utils.getStringFromDate(drink.date!!, Utils.csvHourFormatHM))
                    .append(";")
                    .append(drink.quantity)
                    .append(";")
                    .append(drink.type)
                    .append("\n")
            csv.append(drinkValues)
        }

        return csv.toString()
    }





    fun addDryToLastLeak(date: Date){
        val lastLeak = Leak().queryFirst { sort("startDate", Sort.DESCENDING) }?.takeIf { it.endDate == null } ?: return
        val lastCycle = getLastCycle() ?: return
        lastLeak.endDate = date
        lastLeak.save()
        if (lastLeak.isDroplet){
            lastCycle.dropletWetTime += getWetTimeFor(lastLeak).toInt()
        } else {
            lastCycle.trickleWetTime += getWetTimeFor(lastLeak).toInt()
        }
        lastCycle.save()
        createDBEntry(DBEntryType.Dry, 0, date, "")
    }

    fun createDBEntry(type: DBEntryType, value: Int, date: Date, extraInfo: String){
        DBEntry(type.value, value, date, extraInfo).save()
    }

    fun updateProgressForLastCycle(){
        val lastCycle = getLastCycle() ?: return
        lastCycle.progress = getProgressForLastCycle()
        lastCycle.save()
        lastCycle.save()
    }

    fun getProgressForLastCycle() : Int {
        val lastCycle = getLastCycle() ?: return 0
        var totalWetTime = 0
        val currentWetTime = lastCycle.dropletWetTime + lastCycle.trickleWetTime

        // Get previous cycles
        val previousCycles = getPreviousCycles().takeIf { it.isNotEmpty() } ?: return 0
        for (cycle in previousCycles){
            totalWetTime += cycle.dropletWetTime
            totalWetTime += cycle.trickleWetTime
        }
        totalWetTime /= previousCycles.size
        if (totalWetTime == 0){
            totalWetTime = 1
        }

        val progressPercentage = (100 - (currentWetTime * 100 / totalWetTime)).takeIf { it > 0 } ?: 0

        return progressPercentage
    }

    private fun getPreviousCycles() : List<Cycle> {
        return Cycle().query { lessThan("number", SettingsManager.instance.get(Setting.IntType.LastCycleNumber)) }
    }

    fun deleteAllLogs(){
        DBEntry().deleteAll()
    }

    fun getDBEntries() : List<DBEntry> {
        return DBEntry().queryAll()
    }
}