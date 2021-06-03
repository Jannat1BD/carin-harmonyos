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
        // TODO: Try this one, but maybe you should Mock it
        // TODO: You can even split the responsiblities here to improve readability and testing capabilities
        val wetTime = cycle.getWetTime()
        val previousCycles = DBManager.instance.getCyclesPreviousTo(cycle)
        if (previousCycles.isEmpty()) return 0
        var totalWetTime = previousCycles.sumByLong { it.getWetTime() }
        totalWetTime /= previousCycles.size
        if(totalWetTime == 0L){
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
        val cycle = DBManager.instance.getLastFinishedCycle() ?: return null
        return when (cycle.number) {
            1 -> null
            else -> cycle.getProgress()
        }
    }
}