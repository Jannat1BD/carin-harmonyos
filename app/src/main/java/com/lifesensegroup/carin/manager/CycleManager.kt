package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.enumeration.MeasuringState
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.util.ObjectBoxManager
import com.lifesensegroup.carin.util.Testing
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.*

class CycleManager private constructor() {

    companion object {
        val instance: CycleManager by lazy { CycleManager() }
        const val DAYS_PER_CYCLE = 1
    }

    private val cycles = mutableListOf<Cycle>()
    private var measuringCycle: Cycle? = null

    fun initialize() {
        // This method can be called to refresh in-memory data if needed
        // But we'll always check ObjectBox directly
    }

    fun createNewCycle(): Cycle {
        val cycle = Cycle(
            number = 0,
            startDate = Date(),
            isFinished = false
        )
        val id = ObjectBoxManager.addCycle(cycle)
        cycle.id = id
        return cycle
    }

    fun getCycle(id: Long): Cycle? {
        return ObjectBoxManager.getCycleById(id)
    }

    fun getAllCycles(): List<Cycle> {
        return ObjectBoxManager.getAllCycles()
    }

    fun finishCyclesIfNeeded() {
        val now = Date()
        val allCycles = ObjectBoxManager.getAllCycles()

        allCycles.forEach { cycle ->
            // Use the endDate property directly
            if (!cycle.isFinished && cycle.endDate != null && now.after(cycle.endDate)) {
                cycle.isFinished = true
                ObjectBoxManager.updateCycle(cycle)
            }
        }
    }

    fun isMeasuring(): Boolean {
        // Check ObjectBox for any unfinished cycles
        return ObjectBoxManager.getActiveCycle() != null
    }

    // Optional: add a cycle manually
    fun addCycle(cycle: Cycle) {
        ObjectBoxManager.addCycle(cycle)
    }

    fun stopCycleForSensor() {
        val activeCycle = ObjectBoxManager.getActiveCycle()
        activeCycle?.let {
            it.isFinished = true
            ObjectBoxManager.updateCycle(it)
        }
    }

    fun getMeasuringState(): MeasuringState {
        if (Testing.FAB_UNLOCKED) return MeasuringState.ShouldMeasure

        // Check for active cycles
        if (isMeasuring()) return MeasuringState.Measuring

        // Check last finished cycle using java.time API (replaces Joda-Time)
        val lastFinishedCycle = ObjectBoxManager.getAllCycles()
            .filter { it.isFinished }
            .maxByOrNull { it.startDate?.time ?: 0L }

        // FIXED: Store startDate in a local variable to avoid smart cast error
        lastFinishedCycle?.let { cycle ->
            val startDate = cycle.startDate  // Store in local variable
            if (startDate != null) {
                // Convert Date to LocalDate using java.time API
                val startLocalDate = startDate.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
                val nowLocalDate = LocalDate.now()

                val daysBetween = ChronoUnit.DAYS.between(startLocalDate, nowLocalDate)
                if (daysBetween < 7) {
                    return MeasuringState.ShouldNotMeasure
                }
            }
        }
        return MeasuringState.ShouldMeasure
    }

    fun getActiveCycle(): Cycle? {
        return ObjectBoxManager.getActiveCycle()
    }

    // Helper method to convert Date to LocalDate
    private fun Date.toLocalDate(): LocalDate {
        return this.toInstant()
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
    }
}