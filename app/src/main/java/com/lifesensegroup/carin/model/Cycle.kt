package com.lifesensegroup.carin.model

import com.lifesensegroup.carin.manager.CycleManager
import com.lifesensegroup.carin.manager.ProgressManager
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.sumByLong
import java.util.*

data class Cycle(
    var number: Int? = null,
    var startDate: Date? = null,
    var isFinished: Boolean = false
) {

    /**
     * Returns the end date of the cycle, or null if startDate is null
     */
    fun getEndDate(): Date? {
        return startDate?.let { start ->
            Date(start.time + Utils.MILLIS_IN_A_DAY * CycleManager.DAYS_PER_CYCLE.toLong())
        }
    }


    /**
     * Returns the drinks associated with this cycle
     * Currently returns empty list; implement your own logic
     */
    fun getDrinks(): List<Drink> = emptyList()

    /**
     * Returns the leaks associated with this cycle
     * Currently returns empty list; implement your own logic
     */
    fun getLeaks(): List<Leak> = emptyList()

    /**
     * Returns the total wet time of this cycle
     */
    fun getWetTime(): Long = getLeaks().sumByLong { it.getDuration() ?: 0L }

    /**
     * Returns the progress for this cycle
     */
    fun getProgress(): Int = ProgressManager.instance.calculateProgressFor(this)
}
