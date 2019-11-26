package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.util.sumByLong

class ProgressManager {

    init {
        instance = this
    }

    companion object {
        @JvmStatic
        lateinit var instance: ProgressManager
    }

    fun calculateProgressFor(cycle: Cycle): Int {
        val wetTime = cycle.getWetTime()
        val previousCycles = DBManager.instance.getCyclesPreviousTo(cycle)
        if (previousCycles.isEmpty()) return 0
        var totalWetTime = previousCycles.sumByLong { it.getWetTime() }
        totalWetTime /= previousCycles.size
        if(totalWetTime == 0L){
            totalWetTime = 1
        }
        val progressPercentage = (100 - (wetTime * 100 / totalWetTime))
        return progressPercentage.toInt()
    }

    fun getProgressToShow(): Int? {
        val cycle = DBManager.instance.getLastFinishedCycle() ?: return null
        return when (cycle.number) {
            1 -> null
            else -> cycle.getProgress()
        }
    }
}