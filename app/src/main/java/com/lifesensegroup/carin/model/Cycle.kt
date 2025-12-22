package com.lifesensegroup.carin.model

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import java.util.*
import com.lifesensegroup.carin.manager.DBManager

@Entity
data class Cycle(
    @Id var id: Long = 0,
    var number: Long = 0,      // Changed from Long? to Long
    var startDate: Date? = null,
    var endDate: Date? = null,
    var isFinished: Boolean = false
) {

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