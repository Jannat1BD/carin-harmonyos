/*
 * Created by Francesco Narese on 12/06/18 13:38
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 12/06/18 13:38
 */

package com.lifesensegroup.carin.manager

import android.text.format.DateUtils
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.*
import com.lifesensegroup.carin.util.Utils
import io.realm.Realm
import io.realm.RealmResults
import io.realm.Sort
import io.realm.kotlin.where
import java.util.*

class DBManagerKotlin {

    init {
        instance = this
    }

    companion object {
        lateinit var instance: DBManagerKotlin
    }

    fun addDrinkToLastCycle(type: String, quantity: Int, date: Date){
        val realm = Realm.getDefaultInstance()
        val lastCycle = getLastCycle() ?: return
        // TODO add method to get cycleDay
        val drink = Drink(type, quantity, date, lastCycle, 0)
        realm.beginTransaction()
        realm.copyToRealm(drink)
        lastCycle.drinks.add(drink)
        realm.commitTransaction()
        realm.close()
    }

    fun addLeakToLastCycle(startDate: Date, droplet: Boolean, activity: Int){
        val realm = Realm.getDefaultInstance()
        val lastCycle = getLastCycle() ?: return
        // TODO add method to get cycleDay
        val leak = Leak(activity, droplet, lastCycle, 0, startDate)
        realm.beginTransaction()
        realm.copyToRealm(leak)
        lastCycle.leaks.add(leak)
        realm.commitTransaction()
        realm.close()
    }

    fun getLastCycle() : Cycle? {
        val realm = Realm.getDefaultInstance()
        val cycle = realm.where<Cycle>().equalTo("number", SettingsManager.getInstance().lastCycleNumber).findFirst()
        realm.close()
        return cycle
    }

    fun getCycles(ascending: Boolean) : RealmResults<Cycle> {
        val realm = Realm.getDefaultInstance()
        val cycles = realm.where<Cycle>().findAll()
        if(ascending){
            cycles.sort("number", Sort.ASCENDING)
        } else {
            cycles.sort("number", Sort.DESCENDING)
        }
        realm.close()
        return cycles
    }

    fun getLastFinishedCycle() : Cycle? {
        val cycles = getCycles(false)
        for (cycle in cycles){
            if (cycle.finished){
                return cycle
            }
        }
        return null
    }

    fun getFinishedCycles(ascending: Boolean) : RealmResults<Cycle> {
        val realm = Realm.getDefaultInstance()
        val finishedCycles = realm.where<Cycle>().equalTo("finished", true).findAll()
        if(ascending){
            finishedCycles.sort("number", Sort.ASCENDING)
        } else {
            finishedCycles.sort("number", Sort.DESCENDING)
        }
        realm.close()
        return finishedCycles
    }

    fun getLeaks() : RealmResults<Leak> {
        val realm = Realm.getDefaultInstance()
        val leaks = realm.where<Leak>().findAll()
        realm.close()
        return leaks
    }

    fun getDrinks() : RealmResults<Drink> {
        val realm = Realm.getDefaultInstance()
        val drinks = realm.where<Drink>().findAll()
        realm.close()
        return drinks
    }

    fun getCycle(number: Int) : Cycle? {
        val realm = Realm.getDefaultInstance()
        val cycle = realm.where<Cycle>().equalTo("number", number).findFirst()
        realm.close()
        return cycle
    }

    fun createCycle(number: Int, startDate: Date) : Cycle {
        val realm = Realm.getDefaultInstance()
        val newCycle = Cycle(number, startDate)
        realm.beginTransaction()
        realm.copyToRealm(newCycle)
        realm.commitTransaction()
        realm.close()
        return newCycle
    }

    fun removeLeaksForCycle(number: Int){
        val realm = Realm.getDefaultInstance()
        val leaks = getLeaks()
        realm.beginTransaction()
        for (leak in leaks){
            if (leak.cycle.number!! == number){
                leak.deleteFromRealm()
            }
        }
        realm.commitTransaction()
        realm.close()
    }

    fun removeDrinksFromCycle(number: Int){
        val realm = Realm.getDefaultInstance()
        val drinks = getDrinks()
        realm.beginTransaction()
        for (drink in drinks){
            if (drink.cycle.number!! == number){
                drink.deleteFromRealm()
            }
        }
        realm.commitTransaction()
        realm.close()
    }

    fun removeCycle(number: Int){
        getCycle(number).let {
            val realm = Realm.getDefaultInstance()
            realm.beginTransaction()
            it!!.deleteFromRealm()
            realm.commitTransaction()
            realm.close()
        }
    }

    fun exportDataToCSV() : String {
        val csv = StringBuilder()

        // Cycles
        csv.append(App.context().resources.getString(R.string.csv_labels_cycles))
        val cycles = getCycles(true)
        for (cycle in cycles){
            val cycleValues = StringBuilder()
                    .append(cycle.number)
                    .append(";")
                    .append(Utils.getStringFromDate(cycle.startDate, Utils.dateFormatYMDhm))
                    .append(";")
                    .append(Utils.getStringFromDate(cycle.endDate, Utils.dateFormatYMDhm))
                    .append(";")
                    .append(cycle.finished)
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
                    .append(leak.cycle.number)
                    .append(";")
                    .append(Utils.getStringFromDate(leak.startDate, Utils.dateFormatYMDhm))
                    .append(";")
                    .append(leak.activity)
                    .append(";")
                    .append(leak.droplet)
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
                    .append(drink.cycle.number)
                    .append(";")
                    .append(Utils.getStringFromDate(drink.date, Utils.dateFormatYMDhm))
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
        var leakDuration = leak.endDate.let {
            it!!.time - leak.startDate.time
        }
        if (leakDuration < minimumLeakDuration){
            leakDuration = minimumLeakDuration
        }
        // I return the seconds
        return leakDuration / 1000
    }

    fun addDryToLastLeak(date: Date){
        val realm = Realm.getDefaultInstance()
        val leaks = getLeaks().takeIf { it.count() > 0 } ?: return
        val lastLeak = leaks.sort("startDate", Sort.DESCENDING).first().takeIf { it!!.endDate != null } ?: return
        val lastCycle = getLastCycle() ?: return
        realm.beginTransaction()
        lastLeak.endDate = date
        if (lastLeak.droplet){
            lastCycle.dropletWetTime += getWetTimeFor(lastLeak).toInt()
        } else {
            lastCycle.trickleWetTime += getWetTimeFor(lastLeak).toInt()
        }
        realm.commitTransaction()
        realm.close()

        createLog("dry", 0, date, "")
    }

    fun createLog(type: String, value: Int, date: Date, extraInfo: String){
        val realm = Realm.getDefaultInstance()
        val log = DBLog(type, value, date, extraInfo)
        realm.beginTransaction()
        realm.copyToRealm(log)
        realm.commitTransaction()
        realm.close()
    }

    fun updateProgressForLastCycle(){

    }

    fun getProgressForLastCycle() : Int {
        val lastCycle = getLastCycle() ?: return 0
        var totalWetTime = 0
        val currentWetTime = lastCycle.dropletWetTime + lastCycle.trickleWetTime


        return 0
    }

    fun deleteAllLogs(){
        val realm = Realm.getDefaultInstance()
        val logs = realm.where<DBLog>().findAll()
        realm.beginTransaction()
        logs.deleteAllFromRealm()
        realm.commitTransaction()
        realm.close()
    }

}