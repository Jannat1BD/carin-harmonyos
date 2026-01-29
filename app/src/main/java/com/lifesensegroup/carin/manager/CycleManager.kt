package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.enumeration.MeasuringState
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.util.ObjectBoxManager
import com.lifesensegroup.carin.util.Testing
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.*
import com.lifesensegroup.carin.enumeration.Setting

class CycleManager private constructor() {

    companion object {
        @JvmStatic
        val instance: CycleManager by lazy { CycleManager() }
        const val DAYS_PER_CYCLE = 1
        const val MILLIS_IN_CYCLE = 1000L * 60 * 60 * 24 * DAYS_PER_CYCLE
    }

    fun initialize() {
        // Optional: Can be used for any initialization logic
        // Currently empty since ObjectBox is initialized elsewhere
    }

    fun createNewCycle(): Cycle {
        val startDate = Date()
        val endDate = Date(startDate.time + MILLIS_IN_CYCLE)

        val nextNumber = getNextCycleNumber()

        val cycle = Cycle(
            number = nextNumber,
            startDate = startDate,
            endDate = endDate,
            isFinished = false
        )

        val id = ObjectBoxManager.addCycle(cycle)
        cycle.id = id
        return cycle
    }

    private fun getNextCycleNumber(): Long {
        val allCycles = ObjectBoxManager.getAllCycles()
        return if (allCycles.isEmpty()) {
            1L
        } else {
            val maxNumber = allCycles.maxOfOrNull { it.number ?: 0L } ?: 0L
            maxNumber + 1
        }
    }

    fun addCycle(cycle: Cycle): Cycle {
        // This method is for adding pre-existing cycles
        // Ensure cycle has an end date if not set
        val startDate = cycle.startDate  // Store in local variable
        if (cycle.endDate == null && startDate != null) {
            cycle.endDate = Date(startDate.time + MILLIS_IN_CYCLE)  // Use local variable
        }

        val id = ObjectBoxManager.addCycle(cycle)
        cycle.id = id
        return cycle
    }

    fun getCycle(number: Long): Cycle? {
        return ObjectBoxManager.getCycleByNumber(number)
    }

    fun getCycleById(id: Long): Cycle? {
        return ObjectBoxManager.getCycleById(id)
    }

    fun getAllCycles(): List<Cycle> {
        return ObjectBoxManager.getAllCycles()
    }

    fun getCycles(sortAscending: Boolean = true): List<Cycle> {
        return ObjectBoxManager.getCyclesSortedByNumber(sortAscending)
    }

    fun getLastCycle(): Cycle? {
        return ObjectBoxManager.getActiveCycle() ?:
        ObjectBoxManager.getAllCycles().maxByOrNull { it.startDate?.time ?: 0L }
    }

    fun getLastFinishedCycle(): Cycle? {
        return ObjectBoxManager.getLastFinishedCycle()
    }

    fun finishCyclesIfNeeded() {
        val now = Date()
        val allCycles = ObjectBoxManager.getAllCycles()

        allCycles.forEach { cycle ->
            if (!cycle.isFinished) {
                // Get both dates safely by storing in local variables
                val startDate = cycle.startDate
                val existingEndDate = cycle.endDate

                // Calculate end date if not set
                val endDate = existingEndDate ?: if (startDate != null) {
                    Date(startDate.time + MILLIS_IN_CYCLE)
                } else {
                    null
                }

                if (endDate != null && now.after(endDate)) {
                    cycle.isFinished = true
                    ObjectBoxManager.updateCycle(cycle)
                }
            }
        }
    }

    fun finishCyclesCarinMiniAndPro() {
        val allCycles = ObjectBoxManager.getAllCycles()
        val now = Date()

        allCycles.forEach { cycle ->
            if (!cycle.isFinished) {
                cycle.isFinished = true
                cycle.endDate = now
                ObjectBoxManager.updateCycle(cycle)
            }
        }
    }

    fun isMeasuring(): Boolean {
        return ObjectBoxManager.getActiveCycle() != null
    }

    fun stopCycleForSensor() {
        val activeCycle = ObjectBoxManager.getActiveCycle()
        activeCycle?.let {
            it.isFinished = true
            it.endDate = Date()
            ObjectBoxManager.updateCycle(it)
        }
    }

    fun getMeasuringState(): MeasuringState {
        if (Testing.FAB_UNLOCKED) return MeasuringState.ShouldMeasure

        if (isMeasuring()) return MeasuringState.Measuring

        val lastFinishedCycle = ObjectBoxManager.getAllCycles()
            .filter { it.isFinished }
            .maxByOrNull { it.startDate?.time ?: 0L }

        lastFinishedCycle?.let { cycle ->
            val startDate = cycle.startDate  // Store in local variable
            if (startDate != null) {
                val startLocalDate = startDate.toLocalDate()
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

    fun updateCycle(cycle: Cycle) {
        ObjectBoxManager.updateCycle(cycle)
    }

    fun createCycle(number: Long, startDate: Date): Cycle {
        val endDate = Date(startDate.time + MILLIS_IN_CYCLE)
        val cycle = Cycle(
            number = number,
            startDate = startDate,
            endDate = endDate,
            isFinished = false
        )
        return addCycle(cycle)
    }

    fun removeCycle(number: Long) {
        ObjectBoxManager.deleteCycleByNumber(number)
    }

    fun removeAllCycles() {
        ObjectBoxManager.removeAllCycles()
    }

    fun printSummary() {
        ObjectBoxManager.printDatabaseStats()
    }

    // Helper method to convert Date to LocalDate
    private fun Date.toLocalDate(): LocalDate {
        return this.toInstant()
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
    }

    fun startNewCycle() {
        val cycle = createNewCycle()

        // Mark that user has started measuring
        SettingsManager.instance.set(Setting.BooleanType.HasEverMeasured, true)

        // Show progress not available for first cycle
        // The Home screen will detect cycle.number == 1 and show the message
    }

}