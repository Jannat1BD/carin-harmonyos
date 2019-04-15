package com.lifesensegroup.carin.manager

import android.util.Log
import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.model.Leak
import com.lifesensegroup.carin.util.Utils
import java.util.*

object SensorManagerExternals {

    ///// START only for testing
    var currentDate: Date? = null
    var currentEventType: DBEntryType? = null
    var currentLeakAmount = -1
    var currentActivity = -1
    var fwVersion = 0
    var fwRetriesNr = 0

    fun resetTestVars() {
        currentDate = null
        currentEventType = null
        currentLeakAmount = -1
        currentActivity = -1
        fwVersion = 0
        fwRetriesNr = 0
    }
    // END only for testing

    // set to true and nothing will be saved/set except test variables
    private var isInTestMode = false
    private var expectedEventNumber = 1

    fun enableTestMode() {
        isInTestMode = true
    }

    fun getEventDateFrom(sensorDateString: String) : Long {
        return if (isInTestMode) {
            (getStartDate()?.time ?: 0) + Utils.getMillisFromDateStringHMS(sensorDateString)
        } else {
            (DBManager.instance.getLastCycle()?.startDate?.time ?: 0) + Utils.getMillisFromDateStringHMS(sensorDateString)
        }
    }

    fun getStartDate() : Date? {
        return if (isInTestMode) {
            Date(System.currentTimeMillis())
        } else {
            DBManager.instance.getLastCycle()?.startDate
        }
    }

    fun getExpectedEvent() : Int {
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

    private fun getLastCycleNumber() : Int {
        return if (isInTestMode) {
            1
        } else {
            SettingsManager.instance.get(Setting.IntType.LastCycleNumber)
        }
    }

    private fun shouldPutLeakIn(cycle: Cycle, date: Date, activity: Int) : Boolean {
        var retVal = false

        if (date.before(cycle.endDate!!) && date.after(cycle.startDate!!)) {
            val secondsOfThisEvent = (date.time - cycle.startDate!!.time) / 1000
            var foundDuplicate = false
            for (leak in DBManager.instance.getLeaks()) {
                DBManager.instance.getCycle(leak.cycleNumber!!)?.let { leakCycle ->
                    val secondsOfEventInDB = (leak.startDate!!.time - leakCycle.startDate!!.time) / 1000
                    if (secondsOfEventInDB == secondsOfThisEvent) {
                        foundDuplicate = true
                    }
                }
            }
            if (!foundDuplicate){
                DBManager.instance.addLeakToCycle(date, activity, cycle)
                retVal = true

                createDBEntry(DBEntryType.Leak, date, "Activity: " + activity + " - Day: " + getLastCycleNumber())
            }
        }
        return retVal
    }

    fun addLeakToCycle(date: Date, activity: Int) {
        if (!isInTestMode) {
            DBManager.instance.getLastCycle()?.let { lastCycle ->
                if (!shouldPutLeakIn(lastCycle, date, activity)) {
                    DBManager.instance.getLastFinishedCycle()?.let { lastFinishedCycle ->
                        if (!shouldPutLeakIn(lastFinishedCycle, date, activity)) {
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
            DBManager.instance.createDBEntry(dbEntry, 0, date, extraInfo)
        } else {
            currentEventType = dbEntry
            // date is already saved in addLeakToLastCycle
        }
    }

    fun finishLastLeak(endDate: Date, didDry: Boolean) {
        if (!isInTestMode) {
            DBManager.instance.finishLastLeak(endDate, didDry)
        } else {
            if (didDry) {
                currentEventType = DBEntryType.Dry
                currentDate = endDate
            }
        }
    }

    fun setFWVersion(number : Int){

        if (isInTestMode) {
            fwVersion = number
        }
        else {
            SettingsManager.instance.set((Setting.IntType.SensorFirmwareVersion), number)
        }
    }

    fun getFWVersion() : Int {
        return if (isInTestMode) fwVersion else SettingsManager.instance.get(Setting.IntType.SensorFirmwareVersion)
    }

    fun getLeaks() : List<Leak> {
        return if (!isInTestMode) {
            DBManager.instance.getLeaks()
        } else {
            val leaks = mutableListOf<Leak>()
            val leak1 = Leak(32,1,1, Date(1000))
            leak1.endDate = Date(10000)
            val leak2 = Leak(63, 1, 1, Date(50000))
            leaks.add(leak1)
            leaks.add(leak2)
            leaks
        }
    }

    fun increaseFirmwareRetries() {
        if (isInTestMode) {
            fwRetriesNr++
        } else {
            SettingsManager.instance.set(Setting.IntType.SensorFirmwareUpdateRetries, SettingsManager.instance.get(Setting.IntType.SensorFirmwareUpdateRetries) + 1)
        }
    }

    fun getFirmwareRetries() : Int {
        return if (isInTestMode) fwRetriesNr else SettingsManager.instance.get(Setting.IntType.SensorFirmwareUpdateRetries)
    }

    fun resetFirmwareRetries() {
        if (isInTestMode) {
            fwRetriesNr = 0
        } else {
            SettingsManager.instance.set(Setting.IntType.SensorFirmwareUpdateRetries, 0)
        }
    }

}