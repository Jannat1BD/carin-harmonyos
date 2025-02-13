package com.lifesensegroup.carin.util

import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.model.Leak
import java.util.*

class OtherMigrationsManager {

    init {
        instance = this
    }

    companion object {
        @JvmStatic
        lateinit var instance: OtherMigrationsManager
            private set
    }

    // Local list to store leaks (in-memory alternative to DB)
    private val leaksList: MutableList<Leak> = mutableListOf()

    fun fixLeaksEndDateIfNeeded() {
        if (!SettingsManager.instance.get(Setting.BooleanType.FixedLeaksEndDate)) {

            leaksList.filter { it.endDate != null }.map { leak ->
                val endDate = leak.endDate!!
                leak.getCycle()?.let { cycle ->
                    if (endDate > cycle.getEndDate() || leak.getDuration() == (1000L * 60) || endDate < leak.startDate) {
                        val newEndDate = findClosestNextValidEndDateFor(leak)
                        leak.endDate = newEndDate
                    }
                }
            }

            SettingsManager.instance.set(Setting.BooleanType.FixedLeaksEndDate, true)
        }
    }

    private fun findClosestNextValidEndDateFor(leak: Leak): Date {
        val cycle = leak.getCycle() ?: return Date() // If no cycle, return current date
        var validEndDate = cycle.getEndDate() ?: return Date()

        val newerLeaks = leaksList.filter {
            it.cycleNumber == cycle.number &&
                    it.startDate != null && it.endDate != null &&
                    it.startDate!! > leak.startDate!!
        }

        newerLeaks.map { newerLeak ->
            if (newerLeak.startDate!! < validEndDate) {
                validEndDate = newerLeak.startDate!!
            }
        }

        return validEndDate
    }

    // Function to manually add leaks (since no DB is used)
    fun addLeak(leak: Leak) {
        leaksList.add(leak)
    }
}
