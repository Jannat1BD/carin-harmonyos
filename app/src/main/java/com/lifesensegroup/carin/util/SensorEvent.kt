package com.lifesensegroup.carin.util

import com.lifesensegroup.carin.enumeration.SensorData
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.manager.SensorManagerExternals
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
                         if (!(( SensorManagerExternals.getFWVersion() == 0) || (SensorManagerExternals.getFWVersion() > 20)))  // if reading of FW version went wrong version == 0
                        {
                            // old firmware with old timer format
                            var millis: Long = 0
                            //val dateComponents = dateString.split(":")

                            var t = sensorInputString.split(":")[1].replace("{", "").replace("\"", "")
                            millis += t.toInt() * Utils.MILLIS_IN_A_HOUR
                            t = sensorInputString.split(":")[2].replace("{", "").replace("\"", "")
                            millis += t.toInt() * Utils.MILLIS_IN_A_MINUTE
                            t = sensorInputString.split(":")[3].replace("}", "").replace("\"", "")
                            millis += t.toInt() * Utils.MILLIS_IN_A_SECOND

                            date = Date((DBManager.instance.getLastCycle()?.startDate?.time ?: 0) + millis)
                        }
                        else {
                            var epochTime = value.toLong(10)
                            if (epochTime < 1535708025) { // before aug 2018
                                // probably the set timer was not send to the sensor
                                // so get current time and add the second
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
}