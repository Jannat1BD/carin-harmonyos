package com.lifesensegroup.carin.manager

import android.util.Log
import com.lifesensegroup.carin.model.Cycle

class ProgressManager {

    companion object {
        @JvmStatic
        val instance: ProgressManager by lazy { ProgressManager() }
        private const val TAG = "ProgressManager"
    }

    fun calculateProgressFor(cycle: Cycle): Int {
        return try {
            val wetTime = cycle.getWetTime()

            // Get previous cycles from ObjectBox database via DBManager
            val previousCycles = DBManager.instance.getCyclesPreviousTo(cycle)

            if (previousCycles.isEmpty()) return 0

            var totalWetTime = previousCycles.sumOf { it.getWetTime() }

            // Avoid division by zero
            if (totalWetTime == 0L) totalWetTime = 1L

            var progressPercentage = (100 - (wetTime * 100 / totalWetTime)).toInt()

            // Ensure progress is between 0-100
            when {
                progressPercentage < 0 -> 0
                progressPercentage > 100 -> 100
                else -> progressPercentage
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error calculating progress", e)
            0
        }
    }

    fun getProgressToShow(): Int? {
        return try {
            // Get last finished cycle from ObjectBox via DBManager
            val lastFinishedCycle = DBManager.instance.getLastFinishedCycle() ?: return null

            return when (lastFinishedCycle.number) {
                1L -> null
                else -> lastFinishedCycle.getProgress()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting progress to show", e)
            null
        }
    }

    fun calculateAverageWetTime(): Long {
        return try {
            val cycles = DBManager.instance.getAllCycles()
            if (cycles.isEmpty()) return 0L

            val totalWetTime = cycles.sumOf { it.getWetTime() }
            totalWetTime / cycles.size
        } catch (e: Exception) {
            Log.e(TAG, "Error calculating average wet time", e)
            0L
        }
    }
}