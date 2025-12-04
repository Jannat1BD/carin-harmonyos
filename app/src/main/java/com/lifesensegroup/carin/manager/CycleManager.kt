package com.lifesensegroup.carin.manager
import com.lifesensegroup.carin.enumeration.MeasuringState
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.util.ObjectBoxManager
import com.lifesensegroup.carin.util.Testing
import org.joda.time.Days
import org.joda.time.LocalDate
import java.util.*
class CycleManager private constructor() {

    companion object {
        val instance: CycleManager by lazy { CycleManager() }
        const val DAYS_PER_CYCLE = 1  // Add this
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
      //  return cycles.any { !it.isFinished }
        // Check ObjectBox for any unfinished cycles
        return ObjectBoxManager.getActiveCycle() != null
    }

    // Optional: add a cycle manually
    fun addCycle(cycle: Cycle) {
     //   cycles.add(cycle)
        ObjectBoxManager.addCycle(cycle)
    }

    fun stopCycleForSensor() {
        val activeCycle = ObjectBoxManager.getActiveCycle()
        activeCycle?.let {
            it.isFinished = true
            ObjectBoxManager.updateCycle(it)
        }
    }
  //  fun getMeasuringState(): MeasuringState {
      //  if (Testing.FAB_UNLOCKED) return MeasuringState.ShouldMeasure
      //  if (isMeasuring()) return MeasuringState.Measuring

      //  cycles.sortedBy { it.startDate }.findLast { it.isFinished }?.let { cycle ->
        //    if (Days.daysBetween(LocalDate(cycle.startDate!!), LocalDate(Date())).days < 7) {
        //        return MeasuringState.ShouldNotMeasure
        //    }}
      //  return MeasuringState.ShouldMeasure }


    fun getMeasuringState(): MeasuringState {
        if (Testing.FAB_UNLOCKED) return MeasuringState.ShouldMeasure

        // Check for active cycles
        if (isMeasuring()) return MeasuringState.Measuring

        // Check last finished cycle
        val lastFinishedCycle = ObjectBoxManager.getAllCycles()
            .filter { it.isFinished }
            .maxByOrNull { it.startDate ?: Date(0) }

        lastFinishedCycle?.let { cycle ->
            if (cycle.startDate != null) {
                val daysBetween = Days.daysBetween(
                    LocalDate(cycle.startDate),
                    LocalDate(Date())
                ).days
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
}

