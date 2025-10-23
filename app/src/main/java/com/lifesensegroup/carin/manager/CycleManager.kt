package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.enumeration.MeasuringState
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.util.Testing
import org.joda.time.Days
import org.joda.time.LocalDate
import java.util.*

class CycleManager {

    private val cycles = mutableListOf<Cycle>() // in-memory storage of cycles
    private var measuringCycle: Cycle? = null

    init {
        instance = this
    }

    companion object {
        lateinit var instance: CycleManager

        const val DAYS_PER_CYCLE = 1
        const val MILLIS_IN_CYCLE = 1000 * 60 * 60 * 24 * DAYS_PER_CYCLE
    }

    // Check if there is an active measuring cycle
    fun isMeasuring(): Boolean {
        // If measuringCycle is set, we are measuring
        if (measuringCycle != null) return true

        // Fallback: check last cycle's isFinished flag
        return getLastCycle()?.let { !it.isFinished } ?: false
    }

    fun addCycle(cycle: Cycle) {
        measuringCycle = cycle
        cycles.add(cycle)
    }

    fun getLastCycle(): Cycle? {
        return cycles.maxByOrNull { it.startDate?.time ?: Long.MIN_VALUE }
    }

    fun getAllCycles(): List<Cycle> = cycles

    fun getMeasuringState(): MeasuringState {
        if (Testing.FAB_UNLOCKED) return MeasuringState.ShouldMeasure
        if (isMeasuring()) return MeasuringState.Measuring

        cycles.sortedBy { it.startDate }.findLast { it.isFinished }?.let { cycle ->
            if (Days.daysBetween(LocalDate(cycle.startDate!!), LocalDate(Date())).days < 7) {
                return MeasuringState.ShouldNotMeasure
            }
        }
        return MeasuringState.ShouldMeasure
    }

    fun finishCyclesIfNeeded() {
        val now = Date()
        cycles.forEach { cycle ->
            val endDate = cycle.getEndDate()
            if (endDate != null && !cycle.isFinished && now.time > endDate.time) {
                cycle.isFinished = true
                logEvent("Finished cycle ${cycle.number}")
            }
        }
    }

    fun stopCycleForSensor() {
        measuringCycle?.isFinished = true
        measuringCycle = null
    }

    private fun logEvent(message: String) {
        println(message)
    }
}
