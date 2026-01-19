package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.enumeration.DrinkType
import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.enumeration.Setting  // Add this import
import com.lifesensegroup.carin.model.*
import com.lifesensegroup.carin.util.ObjectBoxManager
import java.util.*
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.manager.CycleManager


class DBManager private constructor() {

    companion object {
        @JvmStatic
        val instance: DBManager by lazy { DBManager() }
    }

    // ===== DBEntry Management =====
    fun createDBEntry(type: DBEntryType, value: Int, date: Date, extraInfo: String): Long {
        val dbEntry = DBEntry(
            type = type.value,
            value = value,
            date = date,
            extraInfo = extraInfo
        )
        return ObjectBoxManager.addDBEntry(dbEntry)
    }

    fun getDBEntries(): List<DBEntry> {
        return ObjectBoxManager.getAllDBEntries()
    }

    fun getDBEntriesByType(type: DBEntryType): List<DBEntry> {
        return ObjectBoxManager.getDBEntriesByType(type.value)
    }

    fun deleteAllLogs() {
        ObjectBoxManager.deleteAllDBEntries()
    }

    // ===== Cycle Management =====
    fun addCycle(cycle: Cycle): Long {
        return ObjectBoxManager.addCycle(cycle)
    }

    fun getCycles(sortAscending: Boolean = true): List<Cycle> {
        return ObjectBoxManager.getCyclesSortedByNumber(sortAscending)
    }

    fun getLastCycle(): Cycle? {
        return ObjectBoxManager.getActiveCycle() ?:
        ObjectBoxManager.getAllCycles().maxByOrNull { it.startDate?.time ?: 0L }
    }

    fun getLastFinishedCycle(): Cycle? {
        return ObjectBoxManager.getLastFinishedCycle()
    }

    fun getCycle(number: Long): Cycle? {
        return ObjectBoxManager.getCycleByNumber(number)
    }

    fun getCycleById(id: Long): Cycle? {
        return ObjectBoxManager.getCycleById(id)
    }

    // Create a cycle with specific number (called by CycleManager)
    fun createCycle(number: Long, startDate: Date): Cycle {
        val endDate = Date(startDate.time + CycleManager.MILLIS_IN_CYCLE)

        val newCycle = Cycle(
            number = number,
            startDate = startDate,
            endDate = endDate,
            isFinished = false
        )
        ObjectBoxManager.addCycle(newCycle)
        return newCycle
    }

    // Helper to get next cycle number
    fun getNextCycleNumber(): Long {
        val allCycles = getCycles()
        return if (allCycles.isEmpty()) {
            1L
        } else {
            val maxNumber = allCycles.maxOfOrNull { it.number ?: 0L } ?: 0L
            maxNumber + 1
        }
    }

    fun updateCycle(cycle: Cycle) {
        ObjectBoxManager.updateCycle(cycle)
    }

    // ===== Drink Management =====
    fun addDrinkTo(cycle: Cycle, type: DrinkType, quantity: Long, date: Date): Long {
        val drink = Drink(
            type = type.name,
            quantity = quantity,
            date = date,
            cycleNumber = cycle.number
        )
        return ObjectBoxManager.addDrink(drink)
    }

    fun getDrinksForCycle(cycle: Cycle): List<Drink> {
        return ObjectBoxManager.getDrinksForCycle(cycle.number ?: 0L)
    }

    fun getDrinks(): List<Drink> {
        return ObjectBoxManager.getAllDrinks()
    }

    // ===== Leak Management =====
    fun addLeakTo(cycle: Cycle, startDate: Date, endDate: Date, activity: Int? = null): Long {
        val cycleNumberInt = cycle.number?.toInt() ?: 0
        val leak = Leak(
            activity = activity,
            cycleNumber = cycleNumberInt,
            startDate = startDate,
            endDate = endDate
        )
        return ObjectBoxManager.addLeak(leak)
    }

    fun getLeaksForCycle(cycle: Cycle): List<Leak> {
        val cycleNumberInt = cycle.number?.toInt() ?: 0
        return ObjectBoxManager.getLeaksForCycle(cycleNumberInt)
    }

    fun getLeaks(): List<Leak> {
        return ObjectBoxManager.getAllLeaks()
    }

    fun getLastLeak(): Leak? {
        return ObjectBoxManager.getLastLeak()
    }

    // ===== Utility Methods =====
    fun removeCycle(number: Long) {
        ObjectBoxManager.deleteCycleByNumber(number)
    }

    fun removeAllData() {
        ObjectBoxManager.clearAllData()
    }

    fun printSummary() {
        ObjectBoxManager.printDatabaseStats()
    }

    // ===== Test Methods =====
    fun createTestDataForExercises() {
        ObjectBoxManager.createTestDataForExercises()
    }

    // ===== Missing methods from old Realm version =====
    fun finishLeak(leak: Leak, endDate: Date, didDry: Boolean) {
        leak.endDate = endDate
        ObjectBoxManager.updateLeak(leak)
        if (didDry) {
            createDBEntry(DBEntryType.Dry, 0, endDate, "")
        }
    }

    fun getPreviousCycles(): List<Cycle> {
        val lastCycleNumber = SettingsManager.instance.get(Setting.IntType.LastCycleNumber).toLong()
        return getCycles().filter { (it.number ?: 0L) < lastCycleNumber }
    }

    fun getCyclesPreviousTo(cycle: Cycle): List<Cycle> {
        return getCycles().filter { (it.number ?: 0L) < (cycle.number ?: 0L) }
    }

    fun exportDataToCSV(): String {
        // Simple version - you can implement full CSV export if needed
        val csv = StringBuilder()
        val cycles = getCycles()

        csv.append("MEASURING DAY;START;END;FINISHED\n")
        for (cycle in cycles) {
            csv.append("${cycle.number};${cycle.startDate};${cycle.endDate};${cycle.isFinished}\n")
        }

        return csv.toString()
    }
}