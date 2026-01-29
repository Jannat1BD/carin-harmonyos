package com.lifesensegroup.carin.model

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import java.util.*
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.manager.ProgressManager
import com.lifesensegroup.carin.manager.CycleManager
import com.lifesensegroup.carin.util.Utils

@Entity
data class Cycle(
    @Id var id: Long = 0,
    var number: Long = 0,
    var startDate: Date? = null,
    var endDate: Date? = null,  // This auto-generates getEndDate()
    var isFinished: Boolean = false
) {

    // Rename to calculateEndDate() to avoid conflict
    fun calculateEndDate(): Date? {
        return startDate?.let { start ->
            Date(start.time + Utils.MILLIS_IN_A_DAY * CycleManager.DAYS_PER_CYCLE)
        }
    }

    // SAME as old Realm getDrinks()
    fun getDrinks(): List<Drink> = DBManager.instance.getDrinksForCycle(this)

    // SAME as old Realm getLeaks()
    fun getLeaks(): List<Leak> = DBManager.instance.getLeaksForCycle(this)

    // SAME as old Realm getWetTime()
    fun getWetTime(): Long = getLeaks().sumOf { it.getDuration() ?: 0L }

    // SAME as old Realm getProgress()
    fun getProgress(): Int {
        return ProgressManager.instance.calculateProgressFor(this)
    }
}