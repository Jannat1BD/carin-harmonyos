package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.model.Cycle

class ProgressManager {

    init {
        instance = this
    }

    companion object {
        @JvmStatic
        lateinit var instance: ProgressManager
    }

    private val cycles = mutableListOf<Cycle>() // In-memory list to manage cycles

    fun addCycle(cycle: Cycle) {
        cycles.add(cycle)
    }

    fun calculateProgressFor(cycle: Cycle): Int {
        val wetTime = cycle.getWetTime()

        // Filter out cycles that were completed before the given cycle
        val previousCycles = cycles.filter { it.number != null && it.number!! < cycle.number!! }

        if (previousCycles.isEmpty()) return 0

        var totalWetTime = previousCycles.sumOf { it.getWetTime() }

        // Avoid division by zero
        if (totalWetTime == 0L) {
            totalWetTime = 1
        }

        var progressPercentage = (100 - (wetTime * 100 / totalWetTime))
        if (progressPercentage < 0) {
            progressPercentage = 0
        }
        if (progressPercentage > 100) {
            progressPercentage = 100
        }
        return progressPercentage.toInt()
    }

    fun getProgressToShow(): Int? {
        val lastFinishedCycle = cycles.filter { it.isFinished && it.number != null }
            .maxByOrNull { it.number!! }
            ?: return null

        return when (lastFinishedCycle.number) {
            1 -> null
            else -> lastFinishedCycle.getProgress()
        }
    }
}

