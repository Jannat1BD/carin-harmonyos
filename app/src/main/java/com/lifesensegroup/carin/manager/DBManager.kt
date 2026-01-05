package com.lifesensegroup.carin.manager

import android.util.Log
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
        private const val TAG = "DBManager"
    }

    // ===== Cycle Management =====

    fun addCycle(cycle: Cycle): Long {
        Log.d(TAG, "Adding cycle: number=${cycle.number}, startDate=${cycle.startDate}")
        return ObjectBoxManager.addCycle(cycle)
    }

    fun getCycles(sortAscending: Boolean = true): List<Cycle> {
        val cycles = ObjectBoxManager.getCyclesSortedByNumber(sortAscending)
        Log.d(TAG, "Retrieved ${cycles.size} cycles (ascending: $sortAscending)")
        return cycles
    }

    /**
     * Get all cycles from database
     */
    fun getAllCycles(): List<Cycle> {
        return try {
            val cycles = ObjectBoxManager.getAllCycles()
            Log.d(TAG, "getAllCycles() found ${cycles.size} cycles")
            cycles
        } catch (e: Exception) {
            Log.e(TAG, "Error getting all cycles", e)
            emptyList()
        }
    }

    /**
     * Get cycles that finished before the specified cycle
     */
    fun getCyclesPreviousTo(cycle: Cycle): List<Cycle> {
        return try {
            val currentNumber = cycle.number ?: return emptyList()
            Log.d(TAG, "Getting cycles previous to cycle number: $currentNumber")

            // Get all cycles and filter for previous finished cycles
            val allCycles = ObjectBoxManager.getAllCycles()
            val previousCycles = allCycles.filter {
                it.isFinished &&
                        it.number != null &&
                        it.number!! < currentNumber
            }

            Log.d(TAG, "Found ${previousCycles.size} previous cycles")
            previousCycles.forEachIndexed { index, c ->
                Log.d(TAG, "  Previous cycle $index: number=${c.number}, finished=${c.isFinished}")
            }

            previousCycles
        } catch (e: Exception) {
            Log.e(TAG, "Error getting cycles previous to cycle", e)
            emptyList()
        }
    }

    /**
     * Get cycles for a specific week (assuming cycle numbers correspond to weeks)
     */
    fun getCyclesForWeek(week: Int): List<Cycle> {
        return try {
            val cycles = ObjectBoxManager.getCyclesForWeek(week)
            Log.d(TAG, "Found ${cycles.size} cycles for week $week")
            cycles
        } catch (e: Exception) {
            Log.e(TAG, "Error getting cycles for week $week", e)
            emptyList()
        }
    }

    fun getLastCycle(): Cycle? {
        val cycle = ObjectBoxManager.getActiveCycle() ?:
        ObjectBoxManager.getAllCycles().maxByOrNull { it.startDate?.time ?: 0L }
        Log.d(TAG, "getLastCycle() returned: ${cycle?.number}")
        return cycle
    }

    fun getLastFinishedCycle(): Cycle? {
        return try {
            val cycle = ObjectBoxManager.getLastFinishedCycle()
            Log.d(TAG, "getLastFinishedCycle() returned: ${cycle?.number}")
            cycle
        } catch (e: Exception) {
            Log.e(TAG, "Error getting last finished cycle", e)
            null
        }
    }

    fun getCycle(number: Long): Cycle? {
        val cycle = ObjectBoxManager.getCycleByNumber(number)
        Log.d(TAG, "getCycle($number) returned: ${cycle?.number}")
        return cycle
    }

    fun getCycleById(id: Long): Cycle? {
        val cycle = ObjectBoxManager.getCycleById(id)
        Log.d(TAG, "getCycleById($id) returned: ${cycle?.number}")
        return cycle
    }

    fun createCycle(number: Long, startDate: Date): Cycle {
        Log.d(TAG, "Creating new cycle: number=$number, startDate=$startDate")
        val newCycle = Cycle(
            number = number,
            startDate = startDate,
            endDate = calculateEndDate(startDate),
            isFinished = false
        )
        ObjectBoxManager.addCycle(newCycle)
        return newCycle
    }

    private fun calculateEndDate(startDate: Date): Date {
        val calendar = Calendar.getInstance()
        calendar.time = startDate
        calendar.add(Calendar.DAY_OF_MONTH, 1) // 1 day cycle
        return calendar.time
    }

    fun updateCycle(cycle: Cycle) {
        Log.d(TAG, "Updating cycle: number=${cycle.number}, finished=${cycle.isFinished}")
        ObjectBoxManager.updateCycle(cycle)
    }

    // ===== Drink Management =====

    fun addDrinkTo(cycle: Cycle, type: DrinkType, quantity: Long, date: Date): Long {
        Log.d(TAG, "Adding drink to cycle ${cycle.number}: type=$type, quantity=$quantity")
        val drink = Drink(
            type = type.name,
            quantity = quantity,
            date = date,
            cycleNumber = cycle.number
        )
        return ObjectBoxManager.addDrink(drink)
    }

    fun getDrinksForCycle(cycle: Cycle): List<Drink> {
        val drinks = ObjectBoxManager.getDrinksForCycle(cycle.number ?: 0L)
        Log.d(TAG, "Found ${drinks.size} drinks for cycle ${cycle.number}")
        return drinks
    }

    fun getDrinks(): List<Drink> {
        val drinks = ObjectBoxManager.getAllDrinks()
        Log.d(TAG, "Found ${drinks.size} total drinks")
        return drinks
    }

    // ===== Leak Management =====

    fun addLeakTo(cycle: Cycle, startDate: Date, endDate: Date, activity: Int? = null): Long {
        Log.d(TAG, "Adding leak to cycle ${cycle.number}: start=$startDate, end=$endDate, activity=$activity")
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
        val leaks = ObjectBoxManager.getLeaksForCycle(cycleNumberInt)
        Log.d(TAG, "Found ${leaks.size} leaks for cycle ${cycle.number}")
        return leaks
    }

    fun getLeaks(): List<Leak> {
        val leaks = ObjectBoxManager.getAllLeaks()
        Log.d(TAG, "Found ${leaks.size} total leaks")
        return leaks
    }

    fun getLastLeak(): Leak? {
        val leak = ObjectBoxManager.getLastLeak()
        Log.d(TAG, "getLastLeak() returned: ${leak?.id}")
        return leak
    }

    // ===== Statistical Methods =====

    fun getTotalWetTimeForWeek(week: Int): Long {
        return try {
            val cycles = getCyclesForWeek(week)
            val totalWetTime = cycles.sumOf { it.getWetTime() }
            Log.d(TAG, "Total wet time for week $week: $totalWetTime ms")
            totalWetTime
        } catch (e: Exception) {
            Log.e(TAG, "Error calculating total wet time for week $week", e)
            0L
        }
    }

    fun getAverageWetTime(): Long {
        return try {
            val cycles = getAllCycles().filter { it.isFinished }
            if (cycles.isEmpty()) {
                Log.d(TAG, "No finished cycles found for average calculation")
                return 0L
            }

            val totalWetTime = cycles.sumOf { it.getWetTime() }
            val average = totalWetTime / cycles.size
            Log.d(TAG, "Average wet time: $average ms (from ${cycles.size} cycles)")
            average
        } catch (e: Exception) {
            Log.e(TAG, "Error calculating average wet time", e)
            0L
        }
    }

    fun getCycleCompletionStats(): Map<Long, Boolean> {
        return try {
            val cycles = getAllCycles()
            // FIXED: Use map instead of associate with "to"
            val stats = cycles.associate {
                (it.number ?: 0L) to it.isFinished
            }
            Log.d(TAG, "Cycle completion stats: $stats")
            stats
        } catch (e: Exception) {
            Log.e(TAG, "Error getting cycle completion stats", e)
            emptyMap()
        }
    }

    // ===== Utility Methods =====

    fun removeCycle(number: Long) {
        Log.d(TAG, "Removing cycle number: $number")
        ObjectBoxManager.deleteCycleByNumber(number)
    }

    fun removeAllData() {
        Log.d(TAG, "Removing all data from database")
        ObjectBoxManager.clearAllData()
    }

    fun printSummary() {
        ObjectBoxManager.printDatabaseStats()
    }

    // ===== Debug Methods =====

    fun createTestDataForExercises() {
        Log.d(TAG, "Creating test data for exercises")
        ObjectBoxManager.createTestDataForExercises()
    }

    fun debugDatabaseState() {
        Log.d(TAG, "=== DATABASE DEBUG INFO ===")

        val cycles = getAllCycles()
        Log.d(TAG, "Total cycles: ${cycles.size}")
        cycles.forEachIndexed { index, cycle ->
            Log.d(TAG, "  Cycle $index: number=${cycle.number}, " +
                    "finished=${cycle.isFinished}, " +
                    "startDate=${cycle.startDate}, " +
                    "endDate=${cycle.endDate}")

            val leaks = getLeaksForCycle(cycle)
            Log.d(TAG, "    Leaks: ${leaks.size}")

            val drinks = getDrinksForCycle(cycle)
            Log.d(TAG, "    Drinks: ${drinks.size}")
        }

        val lastFinished = getLastFinishedCycle()
        Log.d(TAG, "Last finished cycle: ${lastFinished?.number}")

        Log.d(TAG, "=== END DATABASE DEBUG ===")
    }

    /**
     * Get the highest cycle number in the database
     */
    fun getMaxCycleNumber(): Long {
        return try {
            val cycles = getAllCycles()
            val maxNumber = cycles.maxOfOrNull { it.number ?: 0L } ?: 0L
            Log.d(TAG, "Max cycle number: $maxNumber")
            maxNumber
        } catch (e: Exception) {
            Log.e(TAG, "Error getting max cycle number", e)
            0L
        }
    }

    /**
     * Get total number of finished cycles
     */
    fun getFinishedCycleCount(): Int {
        return try {
            val count = getAllCycles().count { it.isFinished }
            Log.d(TAG, "Finished cycles: $count")
            count
        } catch (e: Exception) {
            Log.e(TAG, "Error getting finished cycle count", e)
            0
        }
    }
}