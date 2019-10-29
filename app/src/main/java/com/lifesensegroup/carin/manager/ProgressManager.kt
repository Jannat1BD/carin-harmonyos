package com.lifesensegroup.carin.manager

import com.lifesensegroup.carin.model.Cycle
import com.vicpin.krealmextensions.save

class ProgressManager {

    init {
        instance = this
    }

    companion object {
        @JvmStatic
        lateinit var instance: ProgressManager
    }

    fun calculateProgressFor(cycle: Cycle): Int {
        cycle.wetTime = 0
        cycle.save()
        val wetTime = cycle.wetTime
        val previousCycles = DBManager.instance.getCyclesPreviousTo(cycle)
        if (previousCycles.isEmpty()) return 0
        var totalWetTime = previousCycles.sumBy { it.wetTime }
        totalWetTime /= previousCycles.size
        if(totalWetTime == 0){
            totalWetTime = 1
        }
        val progressPercentage = (100 - (wetTime * 100 / totalWetTime))
        return progressPercentage
    }

    fun getProgressToShow(): Int? {
        val cycle = DBManager.instance.getLastFinishedCycle() ?: return null
        return when (cycle.number) {
            1 -> null
            else -> cycle.progress
        }
    }
}