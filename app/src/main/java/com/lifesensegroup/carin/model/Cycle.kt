package com.lifesensegroup.carin.model

import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.sumByLong
import java.util.*


data class Cycle(
    var number: Int? = null,
    var startDate: Date? = null,
    var isFinished: Boolean = false
) {

    fun getEndDate(): Date? {
        return startDate?.let {
            Date(it.time + Utils.MILLIS_IN_A_DAY * 1) // assuming 1 day per cycle
        }
    }

    fun getDrinks(): List<Drink> = DBManager.instance.getDrinksForCycle(this)
    fun getLeaks(): List<Leak> = DBManager.instance.getLeaksForCycle(this)

    fun getWetTime(): Long = getLeaks().sumByLong { it.getDuration() ?: 0L }
    fun getProgress(): Int = (getDrinks().sumOf { it.quantity ?: 0 } / 100) // example logic
}
