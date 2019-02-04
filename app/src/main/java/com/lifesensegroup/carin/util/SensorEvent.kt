package com.lifesensegroup.carin.util

import com.lifesensegroup.carin.enumeration.SensorData
import java.lang.Exception
import java.util.*

class SensorEvent {

    var eventType: String? = null
    private var epochTime: Long = 0
    var quantity = -1
    var activity = -1
    var date: Date? = null

    fun add(sensorInputString: String) : Boolean {
        var succeeded = false

        try {
            val key = sensorInputString.split(":")[0]
            val value = sensorInputString.split(":")[1]
            value.replace("\"", "")
            value.replace("}", "")

            when {
                key.contains(SensorData.EVENT.name) -> eventType = value
                key.contains(SensorData.TMR.name) -> {
                    try {
                        epochTime = value.toLong(10)
                        if (epochTime < 1535708025) { // before aug 2018
                            // probably the set timer was not send to the sensor
                            // so get current time and add the second
                            val epoch2 = SensorManagerExternals.getStartDate().time / 1000
                            epochTime += epoch2
                        }
                        date = Date(epochTime * 1000)
                    } catch (e: Exception) {
                        e.printStackTrace()
                        date = Date(SensorManagerExternals.getEventDate(value))
                    }
                }
                key.contains(SensorData.QTY.name) -> {
                    try {
                        quantity = value.toInt()
                    } catch (e: NumberFormatException) {
                        e.printStackTrace()
                    }
                }
                key.contains(SensorData.ACT.name) -> {
                    try {
                        activity = value.toInt()
                    } catch (e: NumberFormatException) {
                        e.printStackTrace()
                    }
                }
            }
            succeeded = true
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return succeeded
    }
}