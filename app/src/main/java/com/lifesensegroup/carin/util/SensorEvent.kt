package com.lifesensegroup.carin.util

import com.lifesensegroup.carin.enumeration.SensorData
import com.lifesensegroup.carin.manager.SensorManagerExternals
import java.lang.Exception
import java.util.*

class SensorEvent {

    var eventType: String? = null
    var quantity = -1
    var activity = -1
    var date: Date? = null

    // Store last cycle's start date in memory (since we don't use a DB)
    var lastCycleStartDate: Date? = null

    fun add(sensorInputString: String): Boolean {
        var succeeded = false

        try {
            val key = Utils.getSensorDataKeyFrom(sensorInputString)
            val value = Utils.getSensorDataValueFrom(sensorInputString)

            when {
                key.contains(SensorData.EVENT.name) -> eventType = value
                key.contains(SensorData.TMR.name) -> {
                    try {
                        if (!((SensorManagerExternals.getFWVersion() == 0) || (SensorManagerExternals.getFWVersion() > 20))) {
                            // Old firmware with old timer format
                            var millis: Long = 0

                            var t = sensorInputString.split(":")[1].replace("{", "").replace("\"", "")
                            millis += t.toInt() * Utils.MILLIS_IN_A_HOUR
                            t = sensorInputString.split(":")[2].replace("{", "").replace("\"", "")
                            millis += t.toInt() * Utils.MILLIS_IN_A_MINUTE
                            t = sensorInputString.split(":")[3].replace("}", "").replace("\"", "")
                            millis += t.toInt() * Utils.MILLIS_IN_A_SECOND

                            date = Date((lastCycleStartDate?.time ?: 0) + millis) // ✅ Use lastCycleStartDate instead of DB
                        } else {
                            var epochTime = value.toLong(10)
                            if (epochTime < 1535708025) { // Before Aug 2018
                                // Get current time and add the seconds
                                val epoch2 = (SensorManagerExternals.getStartDate()?.time
                                    ?: System.currentTimeMillis()) / 1000
                                epochTime += epoch2
                            }
                            date = Date(epochTime * 1000)
                        }
                    } catch (e: Exception) {
                        date = Date(SensorManagerExternals.getEventDateFrom(value))
                    }
                }
                key.contains(SensorData.QTY.name) -> quantity = value.toInt()
                key.contains(SensorData.ACT.name) -> activity = value.toInt()
            }
            succeeded = true
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return succeeded
    }

    // Function to update last cycle start date manually (since no DB is used)
    fun updateLastCycleStartDate(startDate: Date) {
        lastCycleStartDate = startDate
    }
}
