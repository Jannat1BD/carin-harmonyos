package com.lifesensegroup.carin.util

import android.content.Context
import com.lifesensegroup.carin.MyObjectBox
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.model.Drink
import com.lifesensegroup.carin.model.Drink_
import com.lifesensegroup.carin.model.Cycle_  // Make sure this import exists
import io.objectbox.BoxStore

object ObjectBoxManager {

    private lateinit var boxStore: BoxStore

    val boxStoreInstance: BoxStore
        get() = boxStore

    /** Initialize ObjectBox (must be called ONCE from Appl.kt) */
    fun init(context: Context) {
        if (::boxStore.isInitialized) return

        boxStore = MyObjectBox.builder()
            .androidContext(context.applicationContext)
            .build()
    }

    /** --------------------- Cycle Methods --------------------- */

    fun addCycle(cycle: Cycle): Long {
        return boxStore.boxFor(Cycle::class.java).put(cycle)
    }

    fun getCycleById(id: Long): Cycle? {
        return boxStore.boxFor(Cycle::class.java).get(id)
    }

    fun getAllCycles(): List<Cycle> {
        return boxStore.boxFor(Cycle::class.java).all
    }

    fun updateCycle(cycle: Cycle): Long {
        return boxStore.boxFor(Cycle::class.java).put(cycle)
    }

    fun deleteCycle(id: Long) {
        boxStore.boxFor(Cycle::class.java).remove(id)
    }

    fun getActiveCycle(): Cycle? {
        return boxStore.boxFor(Cycle::class.java)
            .query()
            .equal(Cycle_.isFinished, false)
            .build()
            .findFirst()
    }

    fun getUnfinishedCycles(): List<Cycle> {
        return boxStore.boxFor(Cycle::class.java)
            .query()
            .equal(Cycle_.isFinished, false)
            .build()
            .find()
    }

    /** --------------------- Drink Methods --------------------- */

    fun addDrink(drink: Drink): Long {
        return boxStore.boxFor(Drink::class.java).put(drink)
    }

    fun updateDrink(drink: Drink): Long {
        return boxStore.boxFor(Drink::class.java).put(drink)
    }

    fun deleteDrink(id: Long) {
        boxStore.boxFor(Drink::class.java).remove(id)
    }

    fun getDrinksForCycle(cycleNumber: Long): List<Drink> {
        return boxStore.boxFor(Drink::class.java)
            .query()
            .equal(Drink_.cycleNumber, cycleNumber)
            .build()
            .find()
    }

    /** --------------------- Close --------------------- */

    fun close() {
        if (::boxStore.isInitialized) {
            boxStore.close()
        }
    }
}