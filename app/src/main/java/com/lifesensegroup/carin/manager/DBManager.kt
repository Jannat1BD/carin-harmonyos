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
import com.lifesensegroup.carin.util.Utils
import com.vicpin.krealmextensions.*
import io.realm.Sort
import java.util.*

class DBManager {

    init {
        instance = this
    }

    companion object {
        lateinit var instance: DBManager
    }

    fun addDrinkToLastCycle(type: String, quantity: Int, date: Date){

        val lastCycle = getLastCycle() ?: return
        val drink = Drink(type, quantity, date, lastCycle, CycleManager.instance.getCycleDayFrom(date, lastCycle))

        executeTransaction {
            drink.save()
            lastCycle.drinks.add(drink)
            lastCycle.save()
        }
    }

    fun addLeakToLastCycle(startDate: Date, isDroplet: Boolean, activity: Int){
        val lastCycle = getLastCycle() ?: return
        val leak = Leak(activity, isDroplet, lastCycle, CycleManager.instance.getCycleDayFrom(startDate, lastCycle), startDate)

        executeTransaction {
            leak.save()
            lastCycle.leaks.add(leak)
            lastCycle.save()
        }
    }

    fun getLastCycle() : Cycle? {
        return Cycle().query { equalTo("number", SettingsManager.getInstance().lastCycleNumber) }
                .takeIf { it.isNotEmpty() }?.first()
    }

    fun getCycles(sort: Sort) : List<Cycle> {
        return Cycle().querySorted("number", sort)
    }

    fun getLastFinishedCycle() : Cycle? {
        //val cycles = Cycle().querySorted("number", Sort.DESCENDING)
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
        return newCycle
    }

    fun removeLeaksForCycle(number: Int){
        executeTransaction {
            for (leak in getLeaks()) {
                if (leak.cycle!!.number == number) {
                    leak.deleteFromRealm()
                }
            }
        }
    }

    fun removeDrinksFromCycle(number: Int){
        executeTransaction {
            for (drink in getDrinks()){
                if (drink.cycle!!.number!! == number){
                    drink.deleteFromRealm()
                }
            }
        }
    }

    fun removeCycle(number: Int){
        Cycle().delete { equalTo("number", number) }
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
                    .append(cycle.leaks.count())
                    .append(";")
                    .append(cycle.drinks.count())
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
                    .append(leak.cycle!!.number)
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
                    .append(drink.cycle!!.number)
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

    fun getWetTimeFor(leak: Leak) : Long {
        val minimumLeakDuration: Long = 60 * 1000
        var leakDuration = leak.endDate?.let {
            it.time - leak.startDate!!.time
        } ?: return 0
        if (leakDuration < minimumLeakDuration){
            leakDuration = minimumLeakDuration
        }
        // I return the seconds
        return leakDuration / 1000
    }

    fun addDryToLastLeak(date: Date){
        val lastLeak = Leak().queryFirst { sort("startDate", Sort.DESCENDING) }.takeIf { it!!.endDate != null } ?: return
        val lastCycle = getLastCycle() ?: return
        executeTransaction {
            lastLeak.endDate = date
            if (lastLeak.isDroplet){
                lastCycle.dropletWetTime += getWetTimeFor(lastLeak).toInt()
            } else {
                lastCycle.trickleWetTime += getWetTimeFor(lastLeak).toInt()
            }
        }
        createDBEntry("dry", 0, date, "")
    }

    fun createDBEntry(type: String, value: Int, date: Date, extraInfo: String){
        DBEntry(type, value, date, extraInfo).save()
    }

    fun updateProgressForLastCycle(){
        val lastCycle = getLastCycle() ?: return
        executeTransaction {
            lastCycle.progress = getProgressForLastCycle()
            lastCycle.save()
        }
    }

    fun getProgressForLastCycle() : Int {
        val lastCycle = getLastCycle() ?: return 0
        var totalWetTime = 0
        val currentWetTime = lastCycle.dropletWetTime + lastCycle.trickleWetTime
        Log.d("Droplet wet time", lastCycle.dropletWetTime.toString())
        Log.d("Trickle wet time", lastCycle.trickleWetTime.toString())
        Log.d("Current wet time", currentWetTime.toString())

        // Get previous cycles
        val previousCycles = Cycle().query { lessThan("number", SettingsManager.getInstance().lastCycleNumber) }
                .takeIf { it.isNotEmpty() } ?: return 0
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

    fun deleteAllLogs(){
        DBEntry().deleteAll()
    }
}