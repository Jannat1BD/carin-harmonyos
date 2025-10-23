package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.enumeration.DrinkType
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.model.*
import com.lifesensegroup.carin.util.Utils
import java.util.*
import com.lifesensegroup.carin.model.Cycle

class DBManager private constructor() {

    init {
        instance = this
    }

    companion object {
        @JvmStatic
        lateinit var instance: DBManager
        const val schemaVersion: Long = 8


        // ✅ Add this function
        fun initialize() {
            if (!::instance.isInitialized) {
                instance = DBManager()
            }
        }
    }

    // In-memory storage instead of Realm
    private val cyclesList = mutableListOf<Cycle>()
    private val drinksList = mutableListOf<Drink>()
    private val leaksList = mutableListOf<Leak>()
    private val dbEntries = mutableListOf<DBEntry>()

    /** CYCLES **/
    fun addCycle(cycle: Cycle) {
        cyclesList.add(cycle)
    }

    fun getLastCycle(): Cycle? =
        cyclesList.maxByOrNull { it.number ?: Int.MIN_VALUE }

    fun getCycles(sortAscending: Boolean = true): List<Cycle> =
        if (sortAscending) cyclesList.sortedBy { it.number }
        else cyclesList.sortedByDescending { it.number }

    fun getCycle(number: Int): Cycle? =
        cyclesList.find { it.number == number }

    fun getLastFinishedCycle(): Cycle? =
        cyclesList.filter { it.isFinished }.maxByOrNull { it.number ?: Int.MIN_VALUE }

    fun createCycle(number: Int, startDate: Date): Cycle {
        val newCycle = Cycle(number, startDate)
        cyclesList.add(newCycle)

        // Finish previous cycles
        val previousCycles = getPreviousCycles()
        for (cycle in previousCycles) {
            cycle.isFinished = true
        }

        return newCycle
    }

    fun getPreviousCycles(): List<Cycle> =
        cyclesList.filter { (it.number ?: 0) < SettingsManager.instance.get(Setting.IntType.LastCycleNumber) }

    fun getCyclesPreviousTo(cycle: Cycle): List<Cycle> =
        cyclesList.filter { (it.number ?: 0) < (cycle.number ?: 0) }

    /** DRINKS **/
    fun addDrinkTo(cycle: Cycle, type: DrinkType, quantity: Int, date: Date) {
        val drink = Drink(
            id = drinksList.size.toLong() + 1,
            type = type.name,
            quantity = quantity,
            date = date,
            cycleNumber = cycle.number?.toInt() // store as Long
        )
        drinksList.add(drink)
    }

    fun getDrinks(): List<Drink> =
        drinksList.sortedBy { it.date }

    fun getDrinksForCycle(cycle: Cycle): List<Drink> =
        drinksList.filter { it.cycleNumber?.toInt() == cycle.number }

    /** LEAKS **/
    fun addLeakTo(cycle: Cycle, startDate: Int, activity: Long){
        val leak = Leak(activity, cycle.number, startDate)
        leaksList.add(leak)
    }

    fun getLeaks(): List<Leak> =
        leaksList.sortedBy { it.startDate }

    fun getLeaksForCycle(cycle: Cycle): List<Leak> =
        leaksList.filter { it.cycleNumber?.toInt() == cycle.number }

    /** DB ENTRIES **/
    fun createDBEntry(type: DBEntryType, value: Int, date: Date, extraInfo: String) {
        val entry = DBEntry(type.value, value, date, extraInfo)
        dbEntries.add(entry)
    }

    fun getDBEntries(): List<DBEntry> = dbEntries

    /** REMOVE **/
    fun removeCycle(number: Int) {
        cyclesList.removeAll { it.number == number }
        drinksList.removeAll { it.cycleNumber?.toInt() == number }
        leaksList.removeAll { it.cycleNumber?.toInt() == number }
    }

    fun deleteAllLogs() {
        dbEntries.clear()
    }

    /** EXPORT CSV **/
    fun exportDataToCSV(): String {
        val csv = StringBuilder()

        // Cycles
        csv.append("MEASURING DAY;START (yyyy/MM/dd - HH:mm);END (yyyy/MM/dd - HH:mm);FINISHED;NUM LEAKS;NUM DRINKS\n")
        val cycles = getCycles()
        for (cycle in cycles) {
            val cycleValues = StringBuilder()
                .append(cycle.number)
                .append(";")
                .append("${Utils.getStringFromDate(cycle.startDate!!, Utils.csvDateFormatYMD)} - ${Utils.getStringFromDate(cycle.startDate!!, Utils.csvHourFormatHM)}")
                .append(";")
                .append("${Utils.getStringFromDate(cycle.getEndDate()!!, Utils.csvDateFormatYMD)} - ${Utils.getStringFromDate(cycle.getEndDate()!!, Utils.csvHourFormatHM)}")
                .append(";")
                .append(cycle.isFinished)
                .append(";")
                .append(getLeaksForCycle(cycle).count())
                .append(";")
                .append(getDrinksForCycle(cycle).count())
                .append("\n")
            csv.append(cycleValues)
        }

        // Leaks
        csv.append("\n\nLEAK;MEASURING DAY;START (yyyy/MM/dd - HH:mm);END (yyyy/MM/dd - HH:mm);DURATION (HH:mm:ss);ACTIVITY\n")
        for (leak in getLeaks()) {
            val startDate = leak.startDate?.let { date ->
                "${Utils.getStringFromDate(date, Utils.csvDateFormatYMD)} - ${Utils.getStringFromDate(date, Utils.csvHourFormatHM)}"
            } ?: "Unknown"

            val endDate = leak.endDate?.let { date ->
                "${Utils.getStringFromDate(date, Utils.csvDateFormatYMD)} - ${Utils.getStringFromDate(date, Utils.csvHourFormatHM)}"
            } ?: run {
                getCycle(leak.cycleNumber?.toInt()!!)!!.let { cycle ->
                    if (cycle.isFinished) {
                        val date = cycle.getEndDate()!!
                        "${Utils.getStringFromDate(date, Utils.csvDateFormatYMD)} - ${Utils.getStringFromDate(date, Utils.csvHourFormatHM)}"
                    } else {
                        "Unfinished"
                    }
                }
            }

            val duration = leak.getDuration()?.let {
                Utils.getTimeIntervalHMSfrom(it / 1000)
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
        csv.append("\n\nDRINK;MEASURING DAY;DATE (yyyy/MM/dd - HH:mm);QUANTITY;TYPE\n")
        for (drink in getDrinks()) {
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

    /** FINISH LEAK **/
    fun finishLeak(leak: Leak, endDate: Date, didDry: Boolean) {
        leak.endDate = endDate
        if (didDry) {
            createDBEntry(DBEntryType.Dry, 0, endDate, "")
        }
    }

    fun getLastLeak(): Leak? =
        leaksList.maxByOrNull { it.startDate?.time ?: Long.MIN_VALUE }
}
