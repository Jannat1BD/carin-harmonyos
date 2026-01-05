package com.lifesensegroup.carin.util

import android.content.Context
import android.util.Log
import com.lifesensegroup.carin.MyObjectBox
import com.lifesensegroup.carin.model.*
import io.objectbox.Box
import io.objectbox.BoxStore
import io.objectbox.query.QueryBuilder

object ObjectBoxManager {

    private lateinit var boxStore: BoxStore

    // Box instances
    private lateinit var cycleBox: Box<Cycle>
    private lateinit var drinkBox: Box<Drink>
    private lateinit var leakBox: Box<Leak>

    private const val TAG = "ObjectBoxManager"

    val boxStoreInstance: BoxStore
        get() = boxStore

    /** Initialize ObjectBox (must be called ONCE from Appl.kt) */
    fun init(context: Context) {
        if (::boxStore.isInitialized) return

        Log.d(TAG, "Initializing ObjectBox...")
        boxStore = MyObjectBox.builder()
            .androidContext(context.applicationContext)
            .build()

        // Initialize boxes
        cycleBox = boxStore.boxFor(Cycle::class.java)
        drinkBox = boxStore.boxFor(Drink::class.java)
        leakBox = boxStore.boxFor(Leak::class.java)

        Log.d(TAG, "ObjectBox initialized successfully")
        printDatabaseStats()
    }

    /** --------------------- Cycle Methods --------------------- */

    fun addCycle(cycle: Cycle): Long {
        Log.d(TAG, "Adding cycle: number=${cycle.number}, finished=${cycle.isFinished}")
        return cycleBox.put(cycle)
    }

    fun getCycleById(id: Long): Cycle? {
        return try {
            cycleBox.get(id)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting cycle by id $id", e)
            null
        }
    }

    @JvmStatic
    fun getCycleByNumber(number: Long): Cycle? {
        return try {
            cycleBox.query()
                .equal(Cycle_.number, number)
                .build()
                .findFirst()
        } catch (e: Exception) {
            Log.e(TAG, "Error getting cycle by number $number", e)
            null
        }
    }

    fun getAllCycles(): List<Cycle> {
        return try {
            cycleBox.all
        } catch (e: Exception) {
            Log.e(TAG, "Error getting all cycles", e)
            emptyList()
        }
    }

    @JvmStatic
    fun getCyclesSortedByNumber(ascending: Boolean = true): List<Cycle> {
        return try {
            val queryBuilder = cycleBox.query()
            if (ascending) {
                queryBuilder.order(Cycle_.number)
            } else {
                queryBuilder.orderDesc(Cycle_.number)
            }
            queryBuilder.build().find()
        } catch (e: Exception) {
            Log.e(TAG, "Error getting cycles sorted by number", e)
            emptyList()
        }
    }

    /**
     * Get cycles for a specific week (assuming cycle numbers correspond to weeks)
     */
    fun getCyclesForWeek(week: Int): List<Cycle> {
        return try {
            cycleBox.query()
                .equal(Cycle_.number, week.toLong())
                .build()
                .find()
        } catch (e: Exception) {
            Log.e(TAG, "Error getting cycles for week $week", e)
            emptyList()
        }
    }

    /**
     * Get cycles with numbers less than the specified number
     */
    fun getCyclesBeforeNumber(maxNumber: Long): List<Cycle> {
        return try {
            cycleBox.query()
                .less(Cycle_.number, maxNumber)
                .build()
                .find()
        } catch (e: Exception) {
            Log.e(TAG, "Error getting cycles before number $maxNumber", e)
            emptyList()
        }
    }

    /**
     * Get finished cycles with numbers less than the specified number
     */
    fun getFinishedCyclesBeforeNumber(maxNumber: Long): List<Cycle> {
        return try {
            cycleBox.query()
                .less(Cycle_.number, maxNumber)
                .and()
                .equal(Cycle_.isFinished, true)
                .build()
                .find()
        } catch (e: Exception) {
            Log.e(TAG, "Error getting finished cycles before number $maxNumber", e)
            emptyList()
        }
    }

    fun getFinishedCycles(): List<Cycle> {
        return try {
            cycleBox.query()
                .equal(Cycle_.isFinished, true)
                .build()
                .find()
        } catch (e: Exception) {
            Log.e(TAG, "Error getting finished cycles", e)
            emptyList()
        }
    }

    fun getUnfinishedCycles(): List<Cycle> {
        return try {
            cycleBox.query()
                .equal(Cycle_.isFinished, false)
                .build()
                .find()
        } catch (e: Exception) {
            Log.e(TAG, "Error getting unfinished cycles", e)
            emptyList()
        }
    }

    fun getLastFinishedCycle(): Cycle? {
        return try {
            cycleBox.query()
                .equal(Cycle_.isFinished, true)
                .orderDesc(Cycle_.startDate)
                .build()
                .findFirst()
        } catch (e: Exception) {
            Log.e(TAG, "Error getting last finished cycle", e)
            null
        }
    }

    /**
     * Get the highest cycle number that is marked as finished
     */
    fun getHighestFinishedCycleNumber(): Long {
        return try {
            cycleBox.query()
                .equal(Cycle_.isFinished, true)
                .orderDesc(Cycle_.number)
                .build()
                .findFirst()?.number ?: 0L
        } catch (e: Exception) {
            Log.e(TAG, "Error getting highest finished cycle number", e)
            0L
        }
    }

    fun getActiveCycle(): Cycle? {
        return try {
            cycleBox.query()
                .equal(Cycle_.isFinished, false)
                .build()
                .findFirst()
        } catch (e: Exception) {
            Log.e(TAG, "Error getting active cycle", e)
            null
        }
    }

    fun updateCycle(cycle: Cycle): Long {
        Log.d(TAG, "Updating cycle: number=${cycle.number}")
        return try {
            cycleBox.put(cycle)
        } catch (e: Exception) {
            Log.e(TAG, "Error updating cycle", e)
            -1L
        }
    }

    fun deleteCycle(id: Long) {
        Log.d(TAG, "Deleting cycle id: $id")
        try {
            cycleBox.remove(id)
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting cycle", e)
        }
    }

    fun deleteCycleByNumber(number: Long) {
        Log.d(TAG, "Deleting cycle number: $number")
        try {
            val cycle = getCycleByNumber(number)
            cycle?.let { cycleBox.remove(it) }
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting cycle by number", e)
        }
    }

    fun removeAllCycles() {
        Log.d(TAG, "Removing all cycles")
        try {
            cycleBox.removeAll()
        } catch (e: Exception) {
            Log.e(TAG, "Error removing all cycles", e)
        }
    }

    /** --------------------- Drink Methods --------------------- */

    fun addDrink(drink: Drink): Long {
        Log.d(TAG, "Adding drink: type=${drink.type}, quantity=${drink.quantity}")
        return try {
            drinkBox.put(drink)
        } catch (e: Exception) {
            Log.e(TAG, "Error adding drink", e)
            -1L
        }
    }

    fun getDrinkById(id: Long): Drink? {
        return try {
            drinkBox.get(id)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting drink by id", e)
            null
        }
    }

    fun getAllDrinks(): List<Drink> {
        return try {
            drinkBox.all
        } catch (e: Exception) {
            Log.e(TAG, "Error getting all drinks", e)
            emptyList()
        }
    }

    fun getDrinksForCycle(cycleNumber: Long): List<Drink> {
        return try {
            drinkBox.query()
                .equal(Drink_.cycleNumber, cycleNumber)
                .build()
                .find()
        } catch (e: Exception) {
            Log.e(TAG, "Error getting drinks for cycle $cycleNumber", e)
            emptyList()
        }
    }

    fun getDrinksSortedByDate(): List<Drink> {
        return try {
            drinkBox.query()
                .orderDesc(Drink_.date)
                .build()
                .find()
        } catch (e: Exception) {
            Log.e(TAG, "Error getting drinks sorted by date", e)
            emptyList()
        }
    }

    fun updateDrink(drink: Drink): Long {
        Log.d(TAG, "Updating drink: id=${drink.id}")
        return try {
            drinkBox.put(drink)
        } catch (e: Exception) {
            Log.e(TAG, "Error updating drink", e)
            -1L
        }
    }

    fun deleteDrink(id: Long) {
        Log.d(TAG, "Deleting drink id: $id")
        try {
            drinkBox.remove(id)
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting drink", e)
        }
    }

    fun removeAllDrinks() {
        Log.d(TAG, "Removing all drinks")
        try {
            drinkBox.removeAll()
        } catch (e: Exception) {
            Log.e(TAG, "Error removing all drinks", e)
        }
    }

    fun removeDrinksForCycle(cycleNumber: Long) {
        Log.d(TAG, "Removing drinks for cycle: $cycleNumber")
        try {
            val drinks = getDrinksForCycle(cycleNumber)
            drinkBox.remove(drinks)
        } catch (e: Exception) {
            Log.e(TAG, "Error removing drinks for cycle", e)
        }
    }

    /** --------------------- Leak Methods --------------------- */

    fun addLeak(leak: Leak): Long {
        Log.d(TAG, "Adding leak: cycle=${leak.cycleNumber}, start=${leak.startDate}")
        return try {
            leakBox.put(leak)
        } catch (e: Exception) {
            Log.e(TAG, "Error adding leak", e)
            -1L
        }
    }

    fun getLeakById(id: Long): Leak? {
        return try {
            leakBox.get(id)
        } catch (e: Exception) {
            Log.e(TAG, "Error getting leak by id", e)
            null
        }
    }

    fun getAllLeaks(): List<Leak> {
        return try {
            leakBox.all
        } catch (e: Exception) {
            Log.e(TAG, "Error getting all leaks", e)
            emptyList()
        }
    }

    fun getLeaksForCycle(cycleNumber: Int): List<Leak> {
        return try {
            leakBox.query()
                .equal(Leak_.cycleNumber, cycleNumber.toLong())
                .build()
                .find()
        } catch (e: Exception) {
            Log.e(TAG, "Error getting leaks for cycle $cycleNumber", e)
            emptyList()
        }
    }

    fun getLeaksForCycleLong(cycleNumber: Long): List<Leak> {
        return getLeaksForCycle(cycleNumber.toInt())
    }

    fun getLeaksSortedByStartDate(): List<Leak> {
        return try {
            leakBox.query()
                .orderDesc(Leak_.startDate)
                .build()
                .find()
        } catch (e: Exception) {
            Log.e(TAG, "Error getting leaks sorted by date", e)
            emptyList()
        }
    }

    fun getLastLeak(): Leak? {
        return try {
            leakBox.query()
                .orderDesc(Leak_.startDate)
                .build()
                .findFirst()
        } catch (e: Exception) {
            Log.e(TAG, "Error getting last leak", e)
            null
        }
    }

    fun updateLeak(leak: Leak): Long {
        Log.d(TAG, "Updating leak: id=${leak.id}")
        return try {
            leakBox.put(leak)
        } catch (e: Exception) {
            Log.e(TAG, "Error updating leak", e)
            -1L
        }
    }

    fun deleteLeak(id: Long) {
        Log.d(TAG, "Deleting leak id: $id")
        try {
            leakBox.remove(id)
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting leak", e)
        }
    }

    fun removeAllLeaks() {
        Log.d(TAG, "Removing all leaks")
        try {
            leakBox.removeAll()
        } catch (e: Exception) {
            Log.e(TAG, "Error removing all leaks", e)
        }
    }

    fun removeLeaksForCycle(cycleNumber: Int) {
        Log.d(TAG, "Removing leaks for cycle: $cycleNumber")
        try {
            val leaks = getLeaksForCycle(cycleNumber)
            leakBox.remove(leaks)
        } catch (e: Exception) {
            Log.e(TAG, "Error removing leaks for cycle", e)
        }
    }

    fun removeLeaksForCycleLong(cycleNumber: Long) {
        removeLeaksForCycle(cycleNumber.toInt())
    }

    /** --------------------- Utility Methods --------------------- */

    fun getDatabaseSize(): Long {
        return try {
            cycleBox.count() + drinkBox.count() + leakBox.count()
        } catch (e: Exception) {
            Log.e(TAG, "Error getting database size", e)
            0L
        }
    }

    fun clearAllData() {
        Log.d(TAG, "Clearing all database data")
        try {
            removeAllCycles()
            removeAllDrinks()
            removeAllLeaks()
        } catch (e: Exception) {
            Log.e(TAG, "Error clearing all data", e)
        }
    }

    fun printDatabaseStats() {
        try {
            val cycleCount = cycleBox.count()
            val drinkCount = drinkBox.count()
            val leakCount = leakBox.count()

            Log.d(TAG, "=== ObjectBox Database Stats ===")
            Log.d(TAG, "Cycles: $cycleCount")
            Log.d(TAG, "Drinks: $drinkCount")
            Log.d(TAG, "Leaks: $leakCount")

            // Additional stats for debugging history button
            val finishedCycles = getFinishedCycles()
            val unfinishedCycles = getUnfinishedCycles()
            val lastFinished = getLastFinishedCycle()

            Log.d(TAG, "Finished cycles: ${finishedCycles.size}")
            Log.d(TAG, "Unfinished cycles: ${unfinishedCycles.size}")
            Log.d(TAG, "Last finished cycle number: ${lastFinished?.number}")
            Log.d(TAG, "Highest finished cycle: ${getHighestFinishedCycleNumber()}")

            // List all cycles for debugging
            getAllCycles().forEach { cycle ->
                Log.d(TAG, "Cycle ${cycle.number}: finished=${cycle.isFinished}, " +
                        "start=${cycle.startDate}, end=${cycle.endDate}")
            }

            Log.d(TAG, "=================================")
        } catch (e: Exception) {
            Log.e(TAG, "Error printing database stats", e)
        }
    }

    /** --------------------- Debug & Test Methods --------------------- */

    fun debugHistoryButtonLogic() {
        Log.d(TAG, "=== Debug History Button Logic ===")

        // Get current state
        val allCycles = getAllCycles()
        val finishedCycles = getFinishedCycles()
        val lastFinished = getLastFinishedCycle()

        Log.d(TAG, "Total cycles: ${allCycles.size}")
        Log.d(TAG, "Finished cycles: ${finishedCycles.size}")
        Log.d(TAG, "Last finished cycle number: ${lastFinished?.number}")
        Log.d(TAG, "Highest finished cycle number: ${getHighestFinishedCycleNumber()}")

        // Week calculation for history button:
        // History button should show if: currentWeek > 1
        // currentWeek = lastFinishedCycleNumber + 1 (if sensor is set)

        if (lastFinished != null) {
            val currentWeek = lastFinished.number?.plus(1) ?: 1
            Log.d(TAG, "Current week calculation: ${lastFinished.number} + 1 = $currentWeek")
            Log.d(TAG, "Should show history button: ${currentWeek > 1}")
        } else {
            Log.d(TAG, "No finished cycles - week is 1")
            Log.d(TAG, "Should show history button: false")
        }

        Log.d(TAG, "=== End Debug ===")
    }

    fun createTestCycle(number: Long, isFinished: Boolean = true): Cycle {
        val cycle = Cycle(
            number = number,
            startDate = java.util.Date(System.currentTimeMillis() - (number * 24 * 60 * 60 * 1000)),
            endDate = java.util.Date(System.currentTimeMillis() - ((number - 1) * 24 * 60 * 60 * 1000)),
            isFinished = isFinished
        )
        return cycle.also {
            addCycle(it)
            Log.d(TAG, "Created test cycle $number (finished: $isFinished)")
        }
    }

    fun createTestCyclesForAllWeeks() {
        Log.d(TAG, "Creating test cycles for all weeks")

        // Create 8 cycles (weeks 1-8) for testing
        for (i in 1L..8L) {
            createTestCycle(i, isFinished = i < 8)
        }

        Log.d(TAG, "Created test cycles for weeks 1-8")
        printDatabaseStats()
    }

    fun createTestDataForExercises() {
        Log.d(TAG, "Creating test data for exercises")

        // Create test cycles if database is empty
        if (getAllCycles().isEmpty()) {

            // Create cycle 1 (finished - week 1 completed)
            val cycle1 = Cycle(
                number = 1,
                startDate = java.util.Date(System.currentTimeMillis() - 2 * 24 * 60 * 60 * 1000),
                endDate = java.util.Date(System.currentTimeMillis() - 1 * 24 * 60 * 60 * 1000),
                isFinished = true
            )
            addCycle(cycle1)

            // Create cycle 2 (current - week 2)
            val cycle2 = Cycle(
                number = 2,
                startDate = java.util.Date(System.currentTimeMillis() - 1 * 24 * 60 * 60 * 1000),
                endDate = java.util.Date(System.currentTimeMillis()),
                isFinished = false
            )
            addCycle(cycle2)

            Log.d(TAG, "Created test cycles 1 and 2 for exercises testing")
            debugHistoryButtonLogic()
        } else {
            Log.d(TAG, "Database already has data, skipping test data creation")
        }
    }

    /**
     * Quick method to setup test data for history button testing
     * Creates: Finished cycle 1, Unfinished cycle 2 (current)
     */
    fun setupTestDataForHistoryButton() {
        Log.d(TAG, "Setting up test data for history button testing")
        clearAllData()

        // Create a finished cycle 1
        createTestCycle(1, true)

        // Create an unfinished cycle 2 (current week)
        createTestCycle(2, false)

        debugHistoryButtonLogic()
        Log.d(TAG, "Test data setup complete. History button should be visible.")
    }

    /** --------------------- Close --------------------- */

    fun close() {
        if (::boxStore.isInitialized) {
            try {
                boxStore.close()
                Log.d(TAG, "ObjectBox closed")
            } catch (e: Exception) {
                Log.e(TAG, "Error closing ObjectBox", e)
            }
        }
    }
}