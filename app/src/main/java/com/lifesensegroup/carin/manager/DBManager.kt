package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.enumeration.DrinkType
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.model.Drink
import com.lifesensegroup.carin.model.Leak
import java.util.*

class DBManager private constructor() {

    private val cyclesList = mutableListOf<Cycle>()
    private val drinksList = mutableListOf<Drink>()
    private val leaksList = mutableListOf<Leak>()

    companion object {
        @JvmStatic
        private var _instance: DBManager? = null

        val instance: DBManager
            get() {
                if (_instance == null) _instance = DBManager()
                return _instance!!
            }

        fun initialize() {
            if (_instance == null) _instance = DBManager()
        }
    }

    // ===== Cycle Management =====
    fun addCycle(cycle: Cycle) {
        cyclesList.add(cycle)
    }

    fun getCycles(sortAscending: Boolean = true): List<Cycle> =
        if (sortAscending) cyclesList.sortedBy { it.number } else cyclesList.sortedByDescending { it.number }

    fun getLastCycle(): Cycle? = cyclesList.maxByOrNull { it.startDate?.time ?: Long.MIN_VALUE }

    fun getCyclesSortedByNumber(): List<Cycle> = getCycles(true)

    fun createCycle(number: Long, startDate: Date): Cycle {
        val newCycle = Cycle(number = number, startDate = startDate)
        cyclesList.add(newCycle)
        return newCycle
    }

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


    fun getDrinksForCycle(cycle: Cycle): List<Drink> =
        drinksList.filter { it.cycleNumber == cycle.number }

    // ===== Leak Management =====
    fun addLeakTo(cycle: Cycle, startDate: Date, endDate: Date, activity: Int? = null) { // Add activity parameter
        val leak = Leak(
            id = leaksList.size.toLong() + 1,
            activity = activity,  // <-- Pass activity
            cycleNumber = cycle.number,
            startDate = startDate,
            endDate = endDate
        )
        leaksList.add(leak)
    }

    fun getLeaksForCycle(cycle: Cycle): List<Leak> =
        leaksList.filter { it.cycleNumber == cycle.number }

    // ===== Debug =====
    fun printSummary() {
        println("Cycles: ${cyclesList.size}, Drinks: ${drinksList.size}, Leaks: ${leaksList.size}")
    }
}
