package com.lifesensegroup.carin.model

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import java.util.*
import com.lifesensegroup.carin.manager.DBManager

@Entity
data class Cycle(
    @Id var id: Long = 0,
    var number: Long? = null,      // cycle number as Long
    var startDate: Date? = null,
    var isFinished: Boolean = false
) {

    fun getEndDate(): Date? {
        return startDate?.let {
            Date(it.time + 24 * 60 * 60 * 1000) // 1 day per cycle
        }
    }

    fun getDrinks(): List<Drink> = DBManager.instance.getDrinksForCycle(this)
    fun getLeaks(): List<Leak> = DBManager.instance.getLeaksForCycle(this)

    // Total wet time in milliseconds
    fun getWetTime(): Long = getLeaks().sumOf { it.getDuration() ?: 0L }

    // Calculate progress as an Int percentage
    fun getProgress(): Int {
        val totalDrinks = getDrinks().sumOf { it.quantity ?: 0L }
        return (totalDrinks / 100L).toInt() // example logic: convert Long to Int
    }
}
