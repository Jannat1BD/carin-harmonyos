package com.lifesensegroup.carin.util

import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.model.Leak
import com.vicpin.krealmextensions.query
import com.vicpin.krealmextensions.save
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

    fun fixLeaksEndDateIfNeeded() {
        if (!SettingsManager.instance.get(Setting.BooleanType.FixedLeaksEndDate)) {

            Leak().query { isNotNull("endDate") }.map { leak ->
                val endDate = leak.endDate!!
                leak.getCycle()?.let { cycle ->
                    if (endDate > cycle.getEndDate() || leak.getDuration() == (1000L * 60) || endDate < leak.startDate) {
                        val newEndDate = findClosestNextValidEndDateFor(leak)
                        leak.endDate = newEndDate
                        leak.save()
                    }
                }
            }

            SettingsManager.instance.set(Setting.BooleanType.FixedLeaksEndDate, true)
        }
    }

    private fun findClosestNextValidEndDateFor(leak: Leak): Date {
        val cycle = leak.getCycle()!!
        var validEndDate = cycle.getEndDate()!!
        val newerLeaks = Leak().query {
            equalTo("cycleNumber", cycle.number)
            greaterThan("startDate", leak.startDate!!)
            lessThan("endDate", cycle.getEndDate()!!)
        }
        newerLeaks.map { leak ->
            if (leak.startDate!! < validEndDate) {
                validEndDate = leak.startDate!!
            }
        }
        return validEndDate
    }


}