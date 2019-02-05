package com.lifesensegroup.carin.util

import com.lifesensegroup.carin.enumeration.SensorData
import com.lifesensegroup.carin.util.SensorManagerExternalsK
import java.lang.Exception
import java.util.*

class SensorEvent {

    var eventType: String? = null
    var quantity = -1
    var activity = -1
    var date: Date? = null

    fun add(sensorInputString: String) : Boolean {
        var succeeded = false

        try {
            val key = Utils.getSensorDataKeyFrom(sensorInputString)
            val value = Utils.getSensorDataValueFrom(sensorInputString)

            when {
                key.contains(SensorData.EVENT.name) -> eventType = value
                key.contains(SensorData.TMR.name) -> {
                    try {
                        var epochTime = value.toLong(10)
                        if (epochTime < 1535708025) { // before aug 2018
                            // probably the set timer was not send to the sensor
                            // so get current time and add the second
                            val epoch2 = SensorManagerExternals.getStartDate().time / 1000
                            epochTime += epoch2
                        }
                        date = Date(epochTime * 1000)
                    } catch (e: Exception) {
                        date = Date(SensorManagerExternalsK.getEventDateFrom(value))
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
}