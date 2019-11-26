/*
 * Created by Francesco Narese on 12/06/18 13:38
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 12/06/18 13:38
 */

package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.model.*
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.enumeration.DrinkType
import com.vicpin.krealmextensions.*
import io.realm.Sort
import java.util.*
import kotlin.math.absoluteValue

class DBManager {

    init {
        instance = this
    }

    companion object {
        lateinit var instance: DBManager
        const val schemaVersion : Long = 8
    }

    fun addDrinkTo(cycle: Cycle, type: DrinkType, quantity: Int, date: Date) {
        val drink = Drink(type.name, quantity, date, cycle.number)
        drink.save()
    }

    fun addLeakTo(cycle: Cycle, startDate: Date, activity: Int){
        val leak = Leak(activity, cycle.number, startDate)
        leak.save()
    }

    fun getLastCycle() : Cycle? {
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

    fun getLeaks() : List<Leak> {
        return Leak().queryAll().sortedBy { it.startDate }
    }

    fun getDrinks() : List<Drink> {
        return Drink().queryAll().sortedBy { it.date }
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

    private fun removeLeaksForCycle(number: Int){
        Leak().delete { equalTo("cycleNumber", number) }
    }

    private fun removeDrinksForCycle(number: Int){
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
        csv.append("MEASURING DAY;START (yyyy/MM/dd - HH:mm);END (yyyy/MM/dd - HH:mm);FINISHED;NUM LEAKS;NUM DRINKS\n")
        val cycles = getCycles(Sort.ASCENDING)
        for (cycle in cycles){
            val cycleValues = StringBuilder()
                    .append(cycle.number)
                    .append(";")
                    .append("${Utils.getStringFromDate(cycle.startDate!!, Utils.csvDateFormatYMD)} - ${Utils.getStringFromDate(cycle.startDate!!, Utils.csvHourFormatHM)}")
                    .append(";")
                    .append("${Utils.getStringFromDate(cycle.getEndDate()!!, Utils.csvDateFormatYMD)} - ${Utils.getStringFromDate(cycle.getEndDate()!!, Utils.csvHourFormatHM)}")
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
        csv.append("LEAK;MEASURING DAY;START (yyyy/MM/dd - HH:mm);END (yyyy/MM/dd - HH:mm);DURATION (HH:mm:ss);ACTIVITY\n")
        val leaks = getLeaks()
        for(leak in leaks){

            val startDate = leak.startDate?.let { date ->
                "${Utils.getStringFromDate(date, Utils.csvDateFormatYMD)} - ${Utils.getStringFromDate(date, Utils.csvHourFormatHM)}"
            } ?: "Unknown"
            val endDate = leak.endDate?.let { date ->
                "${Utils.getStringFromDate(date, Utils.csvDateFormatYMD)} - ${Utils.getStringFromDate(date, Utils.csvHourFormatHM)}"
            } ?: "Unfinished"
            val duration = getWetTimeFor(leak)?.let { seconds ->
                Utils.getTimeIntervalHMSfrom(seconds)
            } ?: "Unfinished"

            val leakValues = StringBuilder()
                    .append(leak.id.toString())
                    .append(";")
                    .append(leak.cycleNumber)
                    .append(";")
                    .append(startDate)
                    .append(";")
                    .append(endDate)
                    .append(";")
                    .append(duration)
                    .append(";")
                    .append(leak.activity)
                    .append("\n")
            csv.append(leakValues)
        }

        // Drinks
        csv.append("\n\n")
        csv.append("DRINK;MEASURING DAY;DATE (yyyy/MM/dd - HH:mm);QUANTITY;TYPE\n")
        val drinks = getDrinks()
        for (drink in drinks){

            val date = drink.date?.let {
                "${Utils.getStringFromDate(it, Utils.csvDateFormatYMD)} - ${Utils.getStringFromDate(it, Utils.csvHourFormatHM)}"
            } ?: "Unknown"

            val drinkValues = StringBuilder()
                    .append(drink.id)
                    .append(";")
                    .append(drink.cycleNumber)
                    .append(";")
                    .append(date)
                    .append(";")
                    .append(drink.quantity)
                    .append(";")
                    .append(drink.type)
                    .append("\n")
            csv.append(drinkValues)
        }

        return csv.toString()
    }

    fun getWetTimeFor(leak: Leak) : Long? {
        val minimumLeakDuration: Long = 60 * 1000
        var leakDuration = leak.startDate?.let { startDate ->
            leak.endDate?.let { endDate ->
                endDate.time - startDate.time
            } ?: return null
        } ?: return null
        if (leakDuration < minimumLeakDuration){
            leakDuration = minimumLeakDuration
        }
        // I return the seconds
        return leakDuration / 1000
    }

    fun finishLastLeak(leak: Leak, endDate: Date, didDry: Boolean){
        leak.startDate?.let { leakStartDate ->
            if ((endDate.time - leakStartDate.time).absoluteValue < CycleManager.MILLIS_IN_CYCLE) {
                leak.endDate = endDate
                leak.save()
                if (didDry) {
                    createDBEntry(DBEntryType.Dry, 0, endDate, "")
                }
            }
        }
    }

    fun getLastLeak(): Leak? {
        return Leak().queryFirst { sort("startDate", Sort.DESCENDING) }
    }

    fun createDBEntry(type: DBEntryType, value: Int, date: Date, extraInfo: String){
        DBEntry(type.value, value, date, extraInfo).save()
    }

    fun getPreviousCycles() : List<Cycle> {
        return Cycle().query { lessThan("number", SettingsManager.instance.get(Setting.IntType.LastCycleNumber)) }
    }

    fun getCyclesPreviousTo(cycle: Cycle): List<Cycle> {
        return Cycle().query { lessThan("number", cycle.number!!) }
    }

    fun deleteAllLogs(){
        DBEntry().deleteAll()
    }

    fun getDBEntries() : List<DBEntry> {
        return DBEntry().queryAll()
    }
}