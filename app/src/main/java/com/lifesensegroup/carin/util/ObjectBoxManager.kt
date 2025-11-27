package com.lifesensegroup.carin.util

import android.content.Context
import com.lifesensegroup.carin.MyObjectBox
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.model.Drink
import com.lifesensegroup.carin.model.Drink_
import io.objectbox.Box
import io.objectbox.BoxStore

object ObjectBoxManager {

    private var boxStore: BoxStore? = null

    /** Public getter for BoxStore */
    val boxStoreInstance: BoxStore
        get() = boxStore ?: throw IllegalStateException(
            "ObjectBox is not initialized. Call ObjectBoxManager.init(context) first."
        )

    /** Initialize ObjectBox only once */
    fun init(context: Context) {
        if (boxStore != null) return
        boxStore = MyObjectBox.builder()
            .androidContext(context.applicationContext)
            .build()
    }

    /** Add a Cycle */
    fun addCycle(cycle: Cycle) {
        val box: Box<Cycle> = boxStoreInstance.boxFor(Cycle::class.java)
        box.put(cycle)
    }

    /** Add a Drink */
    fun addDrink(drink: Drink) {
        val box: Box<Drink> = boxStoreInstance.boxFor(Drink::class.java)
        box.put(drink)
    }

    /** Get Drinks for a Cycle */
    fun getDrinksForCycle(cycleNumber: Long): List<Drink> {
        val box: Box<Drink> = boxStoreInstance.boxFor(Drink::class.java)
        return box.query().equal(Drink_.cycleNumber, cycleNumber).build().find()
    }

    /** Close BoxStore safely */
    fun close() {
        boxStore?.close()
        boxStore = null
    }
}
