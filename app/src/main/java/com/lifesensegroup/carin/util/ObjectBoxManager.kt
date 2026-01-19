package com.lifesensegroup.carin.util

import android.content.Context
import com.lifesensegroup.carin.MyObjectBox
import com.lifesensegroup.carin.model.*
import io.objectbox.Box
import io.objectbox.BoxStore

object ObjectBoxManager {

    private lateinit var boxStore: BoxStore

    // Box instances
    private lateinit var cycleBox: Box<Cycle>
    private lateinit var drinkBox: Box<Drink>
    private lateinit var leakBox: Box<Leak>

    val boxStoreInstance: BoxStore
        get() = boxStore

    /** Initialize ObjectBox (must be called ONCE from Appl.kt) */
    fun init(context: Context) {
        if (::boxStore.isInitialized) return

        boxStore = MyObjectBox.builder()
            .androidContext(context.applicationContext)
            .build()

        // Initialize boxes
        cycleBox = boxStore.boxFor(Cycle::class.java)
        drinkBox = boxStore.boxFor(Drink::class.java)
        leakBox = boxStore.boxFor(Leak::class.java)
    }

    /** --------------------- Cycle Methods --------------------- */

    fun addCycle(cycle: Cycle): Long {
        return cycleBox.put(cycle)
    }

    fun getCycleById(id: Long): Cycle? {
        return cycleBox.get(id)
    }

    @JvmStatic
    fun getCycleByNumber(number: Long): Cycle? {
        return cycleBox.query()
            .equal(Cycle_.number, number)
            .build()
            .findFirst()
    }

    fun getAllCycles(): List<Cycle> {
        return cycleBox.all
    }

    @JvmStatic
    fun getCyclesSortedByNumber(ascending: Boolean = true): List<Cycle> {
        val queryBuilder = cycleBox.query()
        return if (ascending) {
            queryBuilder.order(Cycle_.number)
        } else {
            queryBuilder.orderDesc(Cycle_.number)
        }.build().find()
    }

    fun getFinishedCycles(): List<Cycle> {
        return cycleBox.query()
            .equal(Cycle_.isFinished, true)
            .build()
            .find()
    }

    fun getUnfinishedCycles(): List<Cycle> {
        return cycleBox.query()
            .equal(Cycle_.isFinished, false)
            .build()
            .find()
    }

    fun getLastFinishedCycle(): Cycle? {
        return cycleBox.query()
            .equal(Cycle_.isFinished, true)
            .orderDesc(Cycle_.startDate)
            .build()
            .findFirst()
    }

    fun getActiveCycle(): Cycle? {
        return cycleBox.query()
            .equal(Cycle_.isFinished, false)
            .build()
            .findFirst()
    }

    fun updateCycle(cycle: Cycle): Long {
        return cycleBox.put(cycle)
    }

    fun deleteCycle(id: Long) {
        cycleBox.remove(id)
    }

    fun deleteCycleByNumber(number: Long) {
        val cycle = getCycleByNumber(number)
        cycle?.let { cycleBox.remove(it) }
    }

    fun removeAllCycles() {
        cycleBox.removeAll()
    }

    /** --------------------- Drink Methods --------------------- */

    fun addDrink(drink: Drink): Long {
        return drinkBox.put(drink)
    }

    fun getDrinkById(id: Long): Drink? {
        return drinkBox.get(id)
    }

    fun getAllDrinks(): List<Drink> {
        return drinkBox.all
    }

    fun getDrinksForCycle(cycleNumber: Long): List<Drink> {
        return drinkBox.query()
            .equal(Drink_.cycleNumber, cycleNumber)
            .build()
            .find()
    }

    fun getDrinksSortedByDate(): List<Drink> {
        return drinkBox.query()
            .orderDesc(Drink_.date)
            .build()
            .find()
    }

    fun updateDrink(drink: Drink): Long {
        return drinkBox.put(drink)
    }

    fun deleteDrink(id: Long) {
        drinkBox.remove(id)
    }

    fun removeAllDrinks() {
        drinkBox.removeAll()
    }

    fun removeDrinksForCycle(cycleNumber: Long) {
        val drinks = getDrinksForCycle(cycleNumber)
        drinkBox.remove(drinks)
    }

    /** --------------------- Leak Methods --------------------- */

    fun addLeak(leak: Leak): Long {
        return leakBox.put(leak)
    }

    fun getLeakById(id: Long): Leak? {
        return leakBox.get(id)
    }

    fun getAllLeaks(): List<Leak> {
        return leakBox.all
    }

    fun getLeaksForCycle(cycleNumber: Int): List<Leak> {
        return leakBox.query()
            .equal(Leak_.cycleNumber, cycleNumber.toLong())
            .build()
            .find()
    }

    fun getLeaksForCycleLong(cycleNumber: Long): List<Leak> {
        return getLeaksForCycle(cycleNumber.toInt())
    }

    fun getLeaksSortedByStartDate(): List<Leak> {
        return leakBox.query()
            .orderDesc(Leak_.startDate)
            .build()
            .find()
    }

    fun getLastLeak(): Leak? {
        return leakBox.query()
            .orderDesc(Leak_.startDate)
            .build()
            .findFirst()
    }

    fun updateLeak(leak: Leak): Long {
        return leakBox.put(leak)
    }

    fun deleteLeak(id: Long) {
        leakBox.remove(id)
    }

    fun removeAllLeaks() {
        leakBox.removeAll()
    }

    fun removeLeaksForCycle(cycleNumber: Int) {
        val leaks = getLeaksForCycle(cycleNumber)
        leakBox.remove(leaks)
    }

    fun removeLeaksForCycleLong(cycleNumber: Long) {
        removeLeaksForCycle(cycleNumber.toInt())
    }

    /** --------------------- Utility Methods --------------------- */

    fun getDatabaseSize(): Long {
        return cycleBox.count() + drinkBox.count() + leakBox.count()
    }

    fun clearAllData() {
        removeAllCycles()
        removeAllDrinks()
        removeAllLeaks()
    }

    fun printDatabaseStats() {
        println("=== ObjectBox Database Stats ===")
        println("Cycles: ${cycleBox.count()}")
        println("Drinks: ${drinkBox.count()}")
        println("Leaks: ${leakBox.count()}")
        println("================================")
    }

    /** --------------------- Migration/Test Methods --------------------- */

    fun createTestCycle(number: Long, isFinished: Boolean = true): Cycle {
        val cycle = Cycle(
            number = number,
            startDate = java.util.Date(System.currentTimeMillis() - (number * 24 * 60 * 60 * 1000)),
            endDate = java.util.Date(System.currentTimeMillis() - ((number - 1) * 24 * 60 * 60 * 1000)),
            isFinished = isFinished
        )
        return cycle.also { addCycle(it) }
    }

    fun createTestCyclesForAllWeeks() {
        // Create 8 cycles (weeks 1-8) for testing
        for (i in 1L..8L) {
            createTestCycle(i, isFinished = i < 8)
        }
        println("Created test cycles for weeks 1-8")
    }

    fun createTestDataForExercises() {
        // Create test cycles if database is empty
        if (getAllCycles().isEmpty()) {
            println("Creating test cycles for ExercisesActivity")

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

            println("Created test cycles 1 and 2")
            printDatabaseStats()
        }
    }

    /** --------------------- Close --------------------- */

    fun close() {
        if (::boxStore.isInitialized) {
            boxStore.close()
        }
    }

    fun addDBEntry(dbEntry: DBEntry): Long {
        return boxStore.boxFor(DBEntry::class.java).put(dbEntry)
    }

    fun getAllDBEntries(): List<DBEntry> {
        return boxStore.boxFor(DBEntry::class.java).all
    }

    fun deleteAllDBEntries() {
        boxStore.boxFor(DBEntry::class.java).removeAll()
    }

    fun getDBEntriesByType(type: String): List<DBEntry> {
        val dbEntryBox = boxStore.boxFor(DBEntry::class.java)
        return dbEntryBox.all.filter { it.type == type }
    }

}