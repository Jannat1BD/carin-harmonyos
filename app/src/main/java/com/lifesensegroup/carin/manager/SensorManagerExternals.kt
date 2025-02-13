package com.lifesensegroup.carin.manager

import android.util.Log
import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.model.Leak
import com.lifesensegroup.carin.util.Utils
import java.util.*

data class LeakEntry(
    val cycleNumber: Int,
    val activity: Int,
    val startDate: Date,
    var endDate: Date? = null
)

data class Cycle(
    val cycleDetails: CycleDetails,
    val startDate: Date,
    val endDate: Date?
)

data class CycleDetails(
    val cycleNumber: Int
)

object SensorManagerExternals {

    var currentDate: Date? = null
    var currentEventType: DBEntryType? = null
    var currentLeakAmount = -1
    var currentActivity = -1
    var fwVersion = 0

    fun resetTestVars() {
        currentDate = null
        currentEventType = null
        currentLeakAmount = -1
        currentActivity = -1
        fwVersion = 0
    }

    private var isInTestMode = false
    private var expectedEventNumber = 1

    private var lastCycle: Cycle? = null
    private var lastFinishedCycle: Cycle? = null

    fun enableTestMode() {
        isInTestMode = true
    }

    fun getEventDateFrom(sensorDateString: String): Long {
        return if (isInTestMode) {
            (getStartDate()?.time ?: 0) + Utils.getMillisFromDateStringHMS(sensorDateString)
        } else {
            (lastCycle?.startDate?.time ?: 0) + Utils.getMillisFromDateStringHMS(sensorDateString)
        }
    }

    fun getStartDate(): Date? {
        return if (isInTestMode) {
            Date(System.currentTimeMillis())
        } else {
            lastCycle?.startDate
        }
    }

    fun getExpectedEvent(): Int {
        return if (isInTestMode) {
            expectedEventNumber
        } else {
            SettingsManager.instance.get(Setting.IntType.ExpectedEvent)
        }
    }

    fun increaseExpectedEvent() {
        if (isInTestMode) {
            expectedEventNumber++
        } else {
            SettingsManager.instance.increaseExpectedEvent()
        }
    }

    private fun getLastCycleNumber(): Int {
        return if (isInTestMode) {
            1
        } else {
            SettingsManager.instance.get(Setting.IntType.LastCycleNumber)
        }
    }

    private fun shouldPutLeakIn(cycle: Cycle, date: Date, activity: Int): Boolean {
        return false // Don't save or process leaks anymore
    }

    fun addLeakToCycle(date: Date, activity: Int) {
        if (!isInTestMode) {
            lastCycle?.let { cycle ->
                if (!shouldPutLeakIn(cycle, date, activity)) {
                    lastFinishedCycle?.let { finishedCycle ->
                        if (!shouldPutLeakIn(finishedCycle, date, activity)) {
                            Log.d("Error", "Something wrong with the date of this leak or maybe a very old leak")
                        }
                    }
                }
            }
        } else {
            currentDate = date
            currentActivity = activity
            currentEventType = DBEntryType.Leak
        }
    }

    private fun createDBEntry(dbEntry: DBEntryType, date: Date, extraInfo: String) {
        if (!isInTestMode) {
            // In test mode, just log the event
            Log.d("SensorManager", "DB Entry Created: $dbEntry at $date with info: $extraInfo")
        } else {
            currentEventType = dbEntry
        }
    }

    fun finishLeak(leak: Leak, endDate: Date, didDry: Boolean) {
        if (!isInTestMode) {
            Log.d("SensorManager", "Leak finished: $leak at $endDate")
        } else {
            currentEventType = DBEntryType.Dry
            currentDate = endDate
        }
    }

    fun setFWVersion(number: Int) {
        if (isInTestMode) {
            fwVersion = number
        } else {
            SettingsManager.instance.set(Setting.IntType.SensorFirmwareVersion, number)
        }
    }

    fun getFWVersion(): Int {
        return if (isInTestMode) fwVersion else SettingsManager.instance.get(Setting.IntType.SensorFirmwareVersion)
    }

    fun getLeaks(): List<Leak> {
        return emptyList() // No leaks to return
    }

    private fun getCycle(cycleNumber: Int): Cycle? {
        return null // Not needed since no leaks are saved
    }
}
