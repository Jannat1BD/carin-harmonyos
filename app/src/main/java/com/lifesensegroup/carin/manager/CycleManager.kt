/*
package com.lifesensegroup.carin.manager

//import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.enumeration.MeasuringState
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.util.Testing
import org.joda.time.Days
import org.joda.time.LocalDate
import java.util.*

class CycleManager {

    private val cycles = mutableListOf<Cycle>() // In-memory list to manage cycles

    init {
        instance = this
    }

    companion object {
        lateinit var instance: CycleManager

        const val DAYS_PER_CYCLE = 1
        const val MILLIS_IN_CYCLE = 1000 * 60 * 60 * 24 * DAYS_PER_CYCLE
    }

    fun isMeasuring(): Boolean {
        return getLastCycle()?.let { cycle ->
            !cycle.isFinished
        } ?: false
    }

    fun stopCycleForSensor() {
        SensorManager.getInstance().sendStopCycle()
        SensorManager.getInstance().sendClearFlash()
    }

    fun finishCyclesIfNeeded() {
        val now = Date()
        val sortedCycles = cycles.sortedByDescending { it.startDate }
        for (cycle in sortedCycles) {
            if (now.time > cycle.getEndDate()!!.time && !cycle.isFinished) {
                finishCycle(cycle)

                createDBEntry(DBEntryType.MeasuringDayFinished, cycle.number!!, cycle.getEndDate()!!, "")
                createDBEntry(DBEntryType.Progress, cycle.getProgress(), cycle.getEndDate()!!, "After Day ${cycle.number}")
            }
        }
    }

    fun finishCyclesCarinMiniAndPro() {
        val sortedCycles = cycles.sortedByDescending { it.startDate }
        val now = Date()
        for (cycle in sortedCycles) {
            if (!cycle.isFinished) {
                finishCycle(cycle)
                createDBEntry(DBEntryType.MeasuringDayFinished, cycle.number!!, cycle.getEndDate()!!, "")
                createDBEntry(DBEntryType.Progress, cycle.getProgress(), cycle.getEndDate()!!, "After Day ${cycle.number}")
            }
        }
    }

    private fun finishCycle(cycle: Cycle) {
        cycle.isFinished = true
        // Any additional logic for finishing the cycle can go here
    }

    fun getMeasuringState(): MeasuringState {
        if (Testing.FAB_UNLOCKED) {
            return MeasuringState.ShouldMeasure
        }

        if (isMeasuring()) {
            return MeasuringState.Measuring
        }

        cycles.sortedBy { it.startDate }.findLast { it.isFinished }?.let { cycle ->
            if (Days.daysBetween(LocalDate(cycle.startDate!!), LocalDate(Date())).days < 7) {
                return MeasuringState.ShouldNotMeasure
            }
        }
        return MeasuringState.ShouldMeasure
    }

    // Helper methods to manage cycles in memory
    fun addCycle(cycle: Cycle) {
        cycles.add(cycle)
    }

    fun getLastCycle(): Cycle? {
        return cycles.maxByOrNull { it.startDate }
    }

    fun createDBEntry(type: DBEntryType, number: Int, date: Date, extraInfo: String) {
        // Stub for creating DB entries if needed for logging or events
        println("DBEntry created: type=$type, number=$number, date=$date, extraInfo=$extraInfo")
    }
}  */


package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.enumeration.MeasuringState
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.util.Testing
import org.joda.time.Days
import org.joda.time.LocalDate
import java.util.*

class CycleManager {

    private val cycles = mutableListOf<Cycle>() // In-memory list to manage cycles

    init {
        instance = this
    }

    companion object {
        lateinit var instance: CycleManager

        const val DAYS_PER_CYCLE = 1
        const val MILLIS_IN_CYCLE = 1000 * 60 * 60 * 24 * DAYS_PER_CYCLE
    }

    fun isMeasuring(): Boolean {
        return getLastCycle()?.let { cycle ->
            !cycle.isFinished
        } ?: false
    }

    fun stopCycleForSensor() {
        SensorManager.getInstance().sendStopCycle()
        SensorManager.getInstance().sendClearFlash()
    }

    fun finishCyclesIfNeeded() {
        val now = Date()
        val sortedCycles = cycles.sortedByDescending { it.startDate }
        for (cycle in sortedCycles) {
            val endDate = cycle.getEndDate() // Nullable Date
            if (endDate != null && now.time > endDate.time && !cycle.isFinished) {
                finishCycle(cycle)
                logEvent("Cycle finished: Day ${cycle.number}, End Date: ${endDate.time}")
            }
        }
    }

    fun finishCyclesCarinMiniAndPro() {
        val now = Date()
        val sortedCycles = cycles.sortedByDescending { it.startDate }
        for (cycle in sortedCycles) {
            val endDate = cycle.getEndDate()  // Nullable Date
            if (endDate != null && !cycle.isFinished) {
                finishCycle(cycle)
                logEvent("Cycle finished: Day ${cycle.number}, End Date: ${endDate.time}")
            }
        }
    }



    private fun finishCycle(cycle: Cycle) {
        cycle.isFinished = true
        logEvent("Finished cycle with start date: ${cycle.startDate}")
    }

    fun getMeasuringState(): MeasuringState {
        if (Testing.FAB_UNLOCKED) {
            return MeasuringState.ShouldMeasure
        }

        if (isMeasuring()) {
            return MeasuringState.Measuring
        }

        cycles.sortedBy { it.startDate }.findLast { it.isFinished }?.let { cycle ->
            if (Days.daysBetween(LocalDate(cycle.startDate!!), LocalDate(Date())).days < 7) {
                return MeasuringState.ShouldNotMeasure
            }
        }
        return MeasuringState.ShouldMeasure
    }

    // Helper methods to manage cycles in memory
    fun addCycle(cycle: Cycle) {
        cycles.add(cycle)
    }

    fun getLastCycle(): Cycle? {
       // return cycles.maxByOrNull { it.startDate.time }
        return cycles.maxByOrNull { it.startDate?.time ?: Long.MIN_VALUE }

       // logEvent("Cycle finished: Day ${cycle.number}, End Date: ${endDate.time}")
    }

    // Replacing "DBEntry" logic with a simple log function
    private fun logEvent(message: String) {
        println(message) // Logging the event instead of creating a database entry
    }
}

