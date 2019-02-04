package com.lifesensegroup.carin.util;

import com.lifesensegroup.carin.enumeration.DBEntryType;
import com.lifesensegroup.carin.enumeration.Setting;
import com.lifesensegroup.carin.manager.DBManager;
import com.lifesensegroup.carin.manager.SettingsManager;
import com.lifesensegroup.carin.model.Cycle;
import com.lifesensegroup.carin.model.Leak;

import java.util.Date;

public final  class SensorManagerExternals {

    /* ------ only for testing  --------*/
    static public Date         currentDate = null;                                                  // test variables
    static public DBEntryType  currentEventType = null;
    static public int          currentLeakAmount = -1;
    static public int          currentActivity = -1;

    public static void resetTestVars() {
        currentDate = null;
        currentEventType = null;
        currentLeakAmount = -1;
        currentActivity = -1;
    }

    /* ------ end only for testing -----*/
    private static boolean isInTestMode = false;                                                    // set to true and nothing will be saved/set except test variables
    private static int expectedEventNr = 1;                                                         // defaults to 1


    static public void setTestMode()
    {
        isInTestMode = true;
    }

    static public Long getEventDate(String sensorDateString) {
        long epoch = 0L;

        if (isInTestMode) {
            epoch = getStartDate().getTime() + Utils.INSTANCE.getMillisFromDateStringHMS(sensorDateString);
        } else {
            epoch = DBManager.instance.getLastCycle().getStartDate().getTime() + Utils.INSTANCE.getMillisFromDateStringHMS(sensorDateString);
        }
        return epoch;
    }

    static public  Date getStartDate() {
        if (isInTestMode) {
            return new Date(System.currentTimeMillis());
        } else {
            return DBManager.instance.getLastCycle().getStartDate();
        }
    }

    static public int getExpectedEvent(){
        int retVal = 1;  // just to make sure

        if (isInTestMode) {
            retVal = expectedEventNr;
        } else {
            retVal = SettingsManager.getInstance().get(Setting.IntType.ExpectedEvent);
        }
        return retVal;
    }

    static public void increaseExpectedEvent(){
        if (isInTestMode) {
            expectedEventNr++;
        } else {
            SettingsManager.getInstance().increaseExpectedEvent();
        }
    }

    static public int getLastCycleNumber() {
        int retVal = 0;
        if (isInTestMode) {
            retVal = 1; // just any number will do
        } else {
            retVal = SettingsManager.getInstance().get(Setting.IntType.LastCycleNumber);
        }
        return retVal;
    }

    static private boolean tryPutLeakInthisCycle(Cycle cycle, Date date, int activity)
    {
        boolean retVal = false;

        if (cycle != null)
        {
            if (date.before(cycle.getEndDate()) && date.after(cycle.getStartDate())) {

                // check if it already exists
                long secondsOfThisEvent = (date.getTime()-cycle.getStartDate().getTime())/1000;
                long secondsOfEventInDb = 0;
                boolean foundDublicate = false;
                for (Leak leak : DBManager.instance.getLeaks()) {

                    Cycle leakCycle = DBManager.instance.getCycle(leak.getCycleNumber());
                    secondsOfEventInDb = (leak.getStartDate().getTime() - leakCycle.getStartDate().getTime())/1000;
                    if (secondsOfEventInDb == secondsOfThisEvent)
                        foundDublicate = true;
                }
                if (!foundDublicate) {

                    DBManager.instance.addLeakToCycle(date, activity, cycle);
                    retVal = true;

                    SensorManagerExternals.createDBEntry(
                            DBEntryType.Leak,
                            date,
                            "Activity: " + activity + " - Day: " + String.valueOf(SensorManagerExternals.getLastCycleNumber())
                    );
                }
            }
        }
        return retVal;
    }

    static public void addLeakToCycle(Date date, int activity) {
        if (!isInTestMode) {

            Cycle lastCycle = DBManager.instance.getLastCycle();
            if (!tryPutLeakInthisCycle(lastCycle, date, activity))
            {
                lastCycle = DBManager.instance.getLastFinishedCycle();
                if (!tryPutLeakInthisCycle(lastCycle, date, activity))
                {
                    // something wrong with the date of this leak or maybe a very old leak ?
                }
            }


        } else {
            currentDate = date;
            currentActivity = activity;
        }
    }

    static public void createDBEntry( DBEntryType dbEntry,  Date date, String extraInfo ) {
        if (!isInTestMode) {
            DBManager.instance.createDBEntry(dbEntry, 0, date, extraInfo);
        } else {
            currentEventType = dbEntry;
            // date is already saved in addLeakToLastCycle
            //
        }
    }

    static public void addDryToLastLeak(Date dryDate) {
        if (!isInTestMode) {
            DBManager.instance.addDryToLastLeak(dryDate);
        } else {
            currentEventType = DBEntryType.Dry;
            currentDate = dryDate;
        }
    }



}


