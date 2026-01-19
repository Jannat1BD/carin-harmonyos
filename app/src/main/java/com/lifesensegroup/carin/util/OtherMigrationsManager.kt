package com.lifesensegroup.carin.util

import com.lifesensegroup.carin.model.*
import com.lifesensegroup.carin.enumeration.DrinkType
import com.lifesensegroup.carin.enumeration.DBEntryType  // Add this import
import java.util.*

object OtherMigrationsManager {

    // ===== In-memory lists (like DBManager) =====
    private val cyclesList = mutableListOf<Cycle>()
    private val drinksList = mutableListOf<Drink>()
    private val leaksList = mutableListOf<Leak>()
    private val dbEntriesList = mutableListOf<DBEntry>()
    private val videoExercisesList = mutableListOf<VideoExerciseReference>()

    // ===== Cycle Methods =====
    fun addCycle(cycle: Cycle) {
        cyclesList.add(cycle)
    }

    fun getCycleByNumber(number: Long): Cycle? =
        cyclesList.firstOrNull { it.number == number }

    fun getCycles(sortAscending: Boolean = true): List<Cycle> =
        if (sortAscending) cyclesList.sortedBy { it.number } else cyclesList.sortedByDescending { it.number }

    // ===== Drink Methods =====
    fun addDrink(drink: Drink) {
        drinksList.add(drink)
    }

    fun getDrinksForCycle(cycleNumber: Long): List<Drink> =
        drinksList.filter { it.cycleNumber == cycleNumber }

    fun addDrinkTo(cycle: Cycle, type: DrinkType, quantity: Long, date: Date) {
        val drink = Drink(
            id = drinksList.size.toLong() + 1,
            type = type.name,
            quantity = quantity,
            date = date,
            cycleNumber = cycle.number
        )
        drinksList.add(drink)
    }

    // ===== Leak Methods =====
    fun addLeak(leak: Leak) {
        leaksList.add(leak)
    }

    fun getLeaksForCycle(cycleNumber: Long): List<Leak> =
        leaksList.filter { it.cycleNumber.toLong() == cycleNumber }  // FIXED: Convert Int to Long

    fun addLeakTo(cycle: Cycle, startDate: Date, endDate: Date) {
        val leak = Leak(
            id = leaksList.size.toLong() + 1,
            cycleNumber = cycle.number?.toInt() ?: 0,  // FIXED: Convert Long? to Int
            startDate = startDate,
            endDate = endDate
        )
        leaksList.add(leak)
    }

    // Fix missing endDate if needed
    fun fixLeaksEndDateIfNeeded() {
        leaksList.forEach { leak ->
            if (leak.endDate == null && leak.startDate != null) {
                leak.endDate = leak.startDate
            }
        }
    }

    // ===== DBEntry Methods =====
    fun addDBEntry(entry: DBEntry) {
        dbEntriesList.add(entry)
    }

    fun addDBEntry(type: DBEntryType, value: Int, date: Date, extraInfo: String) {
        val entry = DBEntry(
            id = dbEntriesList.size.toLong() + 1,
            type = type.value,
            value = value,
            date = date,
            extraInfo = extraInfo
        )
        dbEntriesList.add(entry)
    }

    fun getDBEntryByType(type: DBEntryType): DBEntry? =
        dbEntriesList.firstOrNull { it.type == type.value }

    fun getDBEntriesByType(type: DBEntryType): List<DBEntry> =
        dbEntriesList.filter { it.type == type.value }

    // ===== VideoExercise Methods =====
    fun addVideoExercise(video: VideoExerciseReference) {
        videoExercisesList.add(video)
    }

    fun getVideoExercisesForWeek(week: Int): List<VideoExerciseReference> =
        videoExercisesList.filter { it.week == week }

    // ===== Utility =====
    fun printSummary() {
        println("Cycles: ${cyclesList.size}, Drinks: ${drinksList.size}, Leaks: ${leaksList.size}, DBEntries: ${dbEntriesList.size}")
    }
}