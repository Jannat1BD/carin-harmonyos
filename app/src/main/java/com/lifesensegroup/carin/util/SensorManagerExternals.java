package com.lifesensegroup.carin.util;

import android.util.Log;

import com.lifesensegroup.carin.enumeration.DBEntryType;
import com.lifesensegroup.carin.enumeration.Setting;
import com.lifesensegroup.carin.manager.DBManager;
import com.lifesensegroup.carin.manager.SettingsManager;

import java.util.Date;

import static android.content.ContentValues.TAG;

public final  class SensorManagerExternals {

    /* ------ only for testing  --------*/
    static public Date         currentDate = null;                                                  // test variables
    static public DBEntryType  currentEventType = null;
    static public int          currentLeakAmount = -1;
    static public int          currentActivity = -1;
    static public int          fwRetriesNr = 0;
    static public int          fwVersion = 0;

    public static void resetTestVars()
    {
        currentDate = null;
        currentEventType = null;
        currentLeakAmount = -1;
        currentActivity = -1;
        fwRetriesNr = 0;
        fwVersion = 0;
    }

    /* ------ end only for testing -----*/
    private static boolean isInTestMode = false;                                                    // set to true and nothing will be saved/set except test variables
    private static int expectedEventNr = 1;                                                         // defaults to 1


    static public void setTestMode()
    {
        isInTestMode = true;
    }

    static public Long getEventDate(String sensorDateString){
        long epoch = 0L;

        if (isInTestMode)
        {
            epoch = getStartDate().getTime() + Utils.INSTANCE.getMillisFromDateStringHMS(sensorDateString);
        }
        else {
            epoch = DBManager.instance.getLastCycle().getStartDate().getTime() + Utils.INSTANCE.getMillisFromDateStringHMS(sensorDateString);
        }
        return epoch;
    }

    static public  Date getStartDate() {
        if (isInTestMode)
        {
            Date d = new Date(System.currentTimeMillis());
            return d;
        }else {
            return DBManager.instance.getLastCycle().getStartDate();
        }
    }

    static public int getExpectedEvent(){
        int retVal = 1;  // just to make sure

        if (isInTestMode)
        {
            retVal = expectedEventNr;
        }
        else {
            retVal = SettingsManager.getInstance().get(Setting.IntType.ExpectedEvent);
        }
        return retVal;
    }

    static public void increaseExpectedEvent(){

        if (isInTestMode)
        {
            expectedEventNr++;
        }
        else {
            SettingsManager.getInstance().increaseExpectedEvent();
        }
    }

    static public int getLastCycleNumber(){
        int retVal = 0;
        if (isInTestMode)
        {
            retVal = 1; // just any number will do
        }
        else {
            retVal = SettingsManager.getInstance().get(Setting.IntType.LastCycleNumber);
        }
        return retVal;
    }

    static public void addLeakToLastCycle(Date date, boolean isDroplet, int activity)
    {
        if (!isInTestMode) {
            DBManager.instance.addLeakToLastCycle(date,  activity);
        }
        else
        {
            currentDate = date;
            currentActivity = activity;
        }
    }

    static public void createDBEntry( DBEntryType dbEntry, int leakAmount,  Date date, String extraInfo )
    {
        if (!isInTestMode)
            DBManager.instance.createDBEntry(dbEntry, leakAmount, date, extraInfo);
        else
        {
            currentEventType = dbEntry;
            currentLeakAmount = leakAmount;
            // date is already saved in addLeakToLastCycle
            //

        }
    }

    static public void addDryToLastLeak(Date dryDate) {
        if (!isInTestMode)
            DBManager.instance.addDryToLastLeak(dryDate);
        else
        {
            currentEventType = DBEntryType.Dry;
            currentDate = dryDate;
        }
    }



    static public void setFWVersion(int number){

        if (isInTestMode)
        {
            fwVersion = number;
        }
        else {
            SettingsManager.getInstance().set((Setting.IntType.SensorFirmwareVersion), number);
        }
    }

    static public int getFWVersion(){

        int retVal = 0;
        if (isInTestMode)
        {
            retVal = fwVersion;
        }
        else {
            retVal = SettingsManager.getInstance().get(Setting.IntType.SensorFirmwareVersion);
        }
        return retVal;
    }

    static public void increaseFWretries(){

        if (isInTestMode)
        {
            fwRetriesNr++;
        }
        else {
            int a =  SettingsManager.getInstance().get(Setting.IntType.SensorFWUpdateRetries);
            a++;
            SettingsManager.getInstance().set((Setting.IntType.SensorFWUpdateRetries), a);
        }
    }

    static public int getFWretries(){
        int retVal = 0;
        if (isInTestMode)
        {
            retVal = fwRetriesNr;
        }
        else {

            retVal = SettingsManager.getInstance().get(Setting.IntType.SensorFWUpdateRetries);
        }
        return retVal;
    }

    static public void resetFWretries(){

        if (isInTestMode)
        {
            fwRetriesNr = 0;
        }
        else {
            SettingsManager.getInstance().set((Setting.IntType.SensorFWUpdateRetries), 0); // reset the max retries counter
        }
    }


}


