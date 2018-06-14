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
import io.realm.Realm
import io.realm.RealmResults
import io.realm.Sort
import io.realm.kotlin.where
import java.util.*

class DBManager {

    init {
        instance = this
    }

    companion object {
        lateinit var instance: DBManager
    }

    fun addDrinkToLastCycle(type: String, quantity: Int, date: Date){
        //val realm = Realm.getDefaultInstance()
        val lastCycle = getLastCycle() ?: return
        val drink = Drink(type, quantity, date, lastCycle, CycleManager.instance.getCycleDayFrom(date, lastCycle))

        drink.save()
        executeTransaction {
            lastCycle.drinks.add(drink)
        }
        /*
        realm.beginTransaction()
        realm.copyToRealm(drink)
        lastCycle.drinks.add(drink)
        realm.commitTransaction()
        realm.close()
        */
    }

    fun addLeakToLastCycle(startDate: Date, droplet: Boolean, activity: Int){
        //val realm = Realm.getDefaultInstance()
        val lastCycle = getLastCycle() ?: return
        val leak = Leak(activity, droplet, lastCycle, CycleManager.instance.getCycleDayFrom(startDate, lastCycle), startDate)

        leak.save()
        executeTransaction {
            lastCycle.leaks.add(leak)
        }

        /*realm.beginTransaction()
        realm.copyToRealm(leak)
        lastCycle.leaks.add(leak)
        realm.commitTransaction()
        realm.close()*/
    }

    fun getLastCycle() : Cycle? {
        return Cycle().query { equalTo("number", SettingsManager.getInstance().lastCycleNumber) }
                .takeIf { it.isNotEmpty() }?.first()
        /*
        val realm = Realm.getDefaultInstance()
        val cycle = realm.where<Cycle>().equalTo("number", SettingsManager.getInstance().lastCycleNumber).findFirst()
        realm.close()
        return cycle
        */
    }

    fun getCycles(sort: Sort) : List<Cycle> {
        return Cycle().querySorted("number", sort)
        /*
        val realm = Realm.getDefaultInstance()
        val cycles = realm.where<Cycle>().findAll()
        if(ascending){
            cycles.sort("number", Sort.ASCENDING)
        } else {
            cycles.sort("number", Sort.DESCENDING)
        }
        realm.close()
        return cycles
        */
    }

    fun getLastFinishedCycle() : Cycle? {
        //val cycles = Cycle().querySorted("number", Sort.DESCENDING)
        return Cycle().querySorted("number", Sort.DESCENDING) { equalTo("isFinished", true) }
                .takeIf { it.isNotEmpty() }?.first()
/*
        val cycles = getCycles(false)
        for (cycle in cycles){
            if (cycle.finished){
                return cycle
            }
        }
        return null
        */
    }

    fun getFinishedCycles(sort: Sort) : List<Cycle> {

        return Cycle().querySorted("number", sort) { equalTo("isFinished", true) }

        /*
        val realm = Realm.getDefaultInstance()
        val finishedCycles = realm.where<Cycle>().equalTo("finished", true).findAll()
        if(ascending){
            finishedCycles.sort("number", Sort.ASCENDING)
        } else {
            finishedCycles.sort("number", Sort.DESCENDING)
        }
        realm.close()
        return finishedCycles*/
    }

    fun getLeaks() : List<Leak> {
        return Leak().queryAll()
        /*
        val realm = Realm.getDefaultInstance()
        val leaks = realm.where<Leak>().findAll()
        realm.close()
        return leaks*/
    }

    fun getDrinks() : List<Drink> {
        return Drink().queryAll()
        /*
        val realm = Realm.getDefaultInstance()
        val drinks = realm.where<Drink>().findAll()
        realm.close()
        return drinks*/
    }

    fun getCycle(number: Int) : Cycle? {
        return Cycle().queryFirst { equalTo("number", number) }
        /*
        val realm = Realm.getDefaultInstance()
        val cycle = realm.where<Cycle>().equalTo("number", number).findFirst()
        realm.close()
        return cycle
        */
    }

    fun createCycle(number: Int, startDate: Date) : Cycle {
        val newCycle = Cycle(number, startDate)
        newCycle.save()
        return newCycle
        /*
        val realm = Realm.getDefaultInstance()
        val newCycle = Cycle(number, startDate)
        realm.beginTransaction()
        realm.copyToRealm(newCycle)
        realm.commitTransaction()
        realm.close()
        return newCycle*/
    }

    fun removeLeaksForCycle(number: Int){
        executeTransaction {
            for (leak in getLeaks()) {
                if (leak.cycle!!.number == number) {
                    leak.deleteFromRealm()
                }
            }
        }

        /*
        val realm = Realm.getDefaultInstance()
        val leaks = getLeaks()
        realm.beginTransaction()
        for (leak in leaks){
            if (leak.cycle!!.number!! == number){
                leak.deleteFromRealm()
            }
        }
        realm.commitTransaction()
        realm.close()
        */
    }

    fun removeDrinksFromCycle(number: Int){
        executeTransaction {
            for (drink in getDrinks()){
                if (drink.cycle!!.number!! == number){
                    drink.deleteFromRealm()
                }
            }
        }
        /*
        val realm = Realm.getDefaultInstance()
        val drinks = getDrinks()
        realm.beginTransaction()
        for (drink in drinks){
            if (drink.cycle!!.number!! == number){
                drink.deleteFromRealm()
            }
        }
        realm.commitTransaction()
        realm.close()
        */
    }

    fun removeCycle(number: Int){
        Cycle().delete { equalTo("number", number) }
        /*
        getCycle(number)?.let {
            val realm = Realm.getDefaultInstance()
            realm.beginTransaction()
            it.deleteFromRealm()
            realm.commitTransaction()
            realm.close()
        }*/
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
                    .append(Utils.getStringFromDate(cycle!!.startDate!!, Utils.csvDateFormatYMD))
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
        for((index, leak) in leaks.withIndex()){
            var duration = "Unfinished"
            if (leak.endDate != null){
                val wetTime = getWetTimeFor(leak)
                duration = DateUtils.formatElapsedTime(wetTime)
            }
            val leakValues = StringBuilder()
                    .append(index)
                    .append(";")
                    .append(leak.cycle!!.number)
                    .append(";")
                    .append(Utils.getStringFromDate(leak!!.startDate!!, Utils.csvDateFormatYMD))
                    .append(";")
                    .append(leak.activity)
                    .append(";")
                    .append(leak.isDroplet)
                    .append(";")
                    .append(duration)
                    .append("\n")
            csv.append(leakValues)
        }

        // Drinks
        csv.append("\n\n")
        csv.append(App.context().resources.getString(R.string.csv_labels_drinks))
        val drinks = getDrinks()
        for ((index, drink) in drinks.withIndex()){
            val drinkValues = StringBuilder()
                    .append(index)
                    .append(";")
                    .append(drink.cycle!!.number)
                    .append(";")
                    .append(Utils.getStringFromDate(drink!!.date!!, Utils.csvDateFormatYMD))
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

        val leaks = getLeaks().takeIf { it.count() > 0 } ?: return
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
        /*
        val realm = Realm.getDefaultInstance()
        val leaks = getLeaks().takeIf { it.count() > 0 } ?: return
        val lastLeak = leaks.sort("startDate", Sort.DESCENDING).first().takeIf { it!!.endDate != null } ?: return
        val lastCycle = getLastCycle() ?: return
        realm.beginTransaction()
        lastLeak.endDate = date
        if (lastLeak.isDroplet){
            lastCycle.dropletWetTime += getWetTimeFor(lastLeak).toInt()
        } else {
            lastCycle.trickleWetTime += getWetTimeFor(lastLeak).toInt()
        }
        realm.commitTransaction()
        realm.close()

        createDBEntry("dry", 0, date, "")
        */
    }

    fun createDBEntry(type: String, value: Int, date: Date, extraInfo: String){
        //val realm = Realm.getDefaultInstance()
        DBEntry(type, value, date, extraInfo).save()
        /*
        realm.beginTransaction()
        realm.copyToRealm(log)
        realm.commitTransaction()
        realm.close()*/
    }

    fun updateProgressForLastCycle(){
        val lastCycle = getLastCycle() ?: return
        executeTransaction {
            lastCycle.progress = getProgressForLastCycle()
        }
        /*
        val realm = Realm.getDefaultInstance()
        val lastCycle = getLastCycle() ?: return
        realm.beginTransaction()
        lastCycle.progress = getProgressForLastCycle()
        realm.commitTransaction()
        realm.close()
        */
    }

    fun getProgressForLastCycle() : Int {
        //val realm = Realm.getDefaultInstance()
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

        /*
        // Get previous cycles
        val previousCycles = realm.where<Cycle>().lessThan("number", SettingsManager.getInstance().lastCycleNumber).findAll()
                .takeIf { it.size > 0 } ?: return 0
        for (cycle in previousCycles){
            totalWetTime += cycle.dropletWetTime
            totalWetTime += cycle.trickleWetTime
        }
        totalWetTime /= previousCycles.size
        if (totalWetTime == 0){
            totalWetTime = 1
        }

        val progressPercentage = (100 - (currentWetTime * 100 / totalWetTime)).takeIf { it > 0 } ?: 0
        realm.close()

        return progressPercentage*/
    }

    fun deleteAllLogs(){
        DBEntry().deleteAll()
        /*
        val realm = Realm.getDefaultInstance()
        val logs = realm.where<DBEntry>().findAll()
        realm.beginTransaction()
        logs.deleteAllFromRealm()
        realm.commitTransaction()
        realm.close()*/
    }

}