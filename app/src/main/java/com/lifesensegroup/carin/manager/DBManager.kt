package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.enumeration.DrinkType
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.model.Drink
import com.lifesensegroup.carin.model.Leak
import com.lifesensegroup.carin.util.ObjectBoxManager
import java.util.*

class DBManager private constructor() {

    companion object {
        @JvmStatic
        val instance: DBManager by lazy { DBManager() }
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


    private fun calculateEndDate(startDate: Date): Date {
        val calendar = Calendar.getInstance()
        calendar.time = startDate
        calendar.add(Calendar.DAY_OF_MONTH, 1) // 1 day cycle
        return calendar.time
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
}