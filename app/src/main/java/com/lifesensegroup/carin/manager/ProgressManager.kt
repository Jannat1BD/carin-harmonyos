package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.model.Cycle

class ProgressManager private constructor() {

    companion object {
        @JvmStatic
        val instance: ProgressManager by lazy { ProgressManager() }
    }

    // EXACTLY same as old Realm calculateProgressFor()
    fun calculateProgressFor(cycle: Cycle): Int {
        // For cycle 1, return 0 (no progress to show)
        if (cycle.number == 1L) return 0

        val wetTime = cycle.getWetTime()
        val previousCycles = DBManager.instance.getCyclesPreviousTo(cycle)

        if (previousCycles.isEmpty()) return 0

        var totalWetTime = previousCycles.sumOf { it.getWetTime() }
        totalWetTime /= previousCycles.size

        if (totalWetTime == 0L) {
            totalWetTime = 1L
        }

        var progressPercentage = (100 - (wetTime * 100 / totalWetTime)).toInt()

        if (progressPercentage < 0) progressPercentage = 0
        if (progressPercentage > 100) progressPercentage = 100

        return progressPercentage
    }

    // EXACTLY same as old Realm getProgressToShow()
    fun getProgressToShow(): Int? {
        val cycle = DBManager.instance.getLastFinishedCycle() ?: return null

        // For cycle 1, return null (no progress to show)
        if (cycle.number == 1L) return null

        return cycle.getProgress()
    }

    // NEW: Simple method to check if progress should be shown
    fun shouldShowProgress(): Boolean {
        val lastCycle = DBManager.instance.getLastFinishedCycle() ?: return false
        return lastCycle.number > 1L  // Show progress only from cycle 2
    }
}