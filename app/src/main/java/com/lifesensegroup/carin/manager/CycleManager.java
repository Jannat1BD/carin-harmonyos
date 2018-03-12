package com.lifesensegroup.carin.manager;

import android.app.Activity;
import android.content.Context;
import android.util.Pair;

import com.lifesensegroup.carin.model.Cycle;

import java.util.Calendar;
import java.util.Date;

import io.realm.Realm;
import io.realm.RealmResults;

/**
 * Created by Enric Mayas Márquez on 14/01/16.
 * Copyright (C) 2016 Zinc
 */
public class CycleManager {
    private static CycleManager ourInstance = new CycleManager();
    private final int NUM_CYCLES = 7;
    //private int currentCycleNumber;

    // FRA: Number of days per cycle
    private final int NUM_DAYS_CYCLE = 1;

    private final int WEEK_DAYS = 7;

    private final long MILLIS_IN_A_DAY = 1000*60*60*24;

    private Activity delegate;

    public static CycleManager getInstance() {
        return ourInstance;
    }

   /* public <Cycle, Realm> getLastCycle() {
        return currentCycle;
    }

    public void setCurrentCycle(int currentCycleNumber) {
        this.currentCycleNumber = currentCycleNumber;
    }*/

    private CycleManager() {
        //currentCycleNumber = 0;

        /* Code to calculate current cycle given a list of cycles
        //Get current cycle
        Pair<RealmResults<Cycle>, Realm> results = DBManager.getInstance().getCycles(true, applicationContext);
        Realm realm = results.second;
        RealmResults<Cycle> cycles = results.first;
        Calendar now = Calendar.getInstance();
        long nowMillis = now.getTimeInMillis();
        for (Cycle cycle : cycles){
            Calendar cycleStart = Calendar.getInstance();
            cycleStart.set(Calendar.YEAR, cycle.getYear());
            cycleStart.set(Calendar.MONTH, cycle.getMonth());
            cycleStart.set(Calendar.DAY_OF_MONTH, cycle.getDay());
            cycleStart.set(Calendar.HOUR_OF_DAY, cycle.getHour());
            cycleStart.set(Calendar.MINUTE, cycle.getMinute());
            if(nowMillis > cycleStart.getTimeInMillis()){
                currentCycle = cycle;
            }
        }
        realm.close();*/
    }

    public Calendar getCurrentCycleDate(Context applicationContext, boolean endDate){
        Pair<Cycle,Realm> res = DBManager.getInstance().getLastCycle(applicationContext);
        Realm realm = res.second;
        Cycle currentCycle = res.first;
        Calendar cycleDate = Calendar.getInstance();
        cycleDate.set(Calendar.YEAR, currentCycle.getYear());
        cycleDate.set(Calendar.MONTH, currentCycle.getMonth());
        cycleDate.set(Calendar.DAY_OF_MONTH, currentCycle.getDay());
        cycleDate.set(Calendar.HOUR_OF_DAY, currentCycle.getHour());
        cycleDate.set(Calendar.MINUTE, currentCycle.getMinute());
        // FRA: Changed the number from 3 to variable
        if(endDate) cycleDate.add(Calendar.DAY_OF_MONTH, NUM_DAYS_CYCLE);
        realm.close();
        return cycleDate;
    }

    public boolean isCurrentCycleFinished(Context applicationContext){
        Pair<Cycle,Realm> res = DBManager.getInstance().getLastCycle(applicationContext);
        Realm realm = res.second;
        Cycle currentCycle = res.first;
        boolean finished = currentCycle.isFinished();
        realm.close();
        return finished;
    }

    public Calendar getCycleDate(Context applicationContext, Cycle cycle, boolean endDate){
        Calendar cycleDate = Calendar.getInstance();
        cycleDate.set(Calendar.YEAR, cycle.getYear());
        cycleDate.set(Calendar.MONTH, cycle.getMonth());
        cycleDate.set(Calendar.DAY_OF_MONTH, cycle.getDay());
        cycleDate.set(Calendar.HOUR_OF_DAY, cycle.getHour());
        cycleDate.set(Calendar.MINUTE, cycle.getMinute());
        // FRA: Changed the number from 3 to variable
        if(endDate)
            cycleDate.add(Calendar.DAY_OF_MONTH, NUM_DAYS_CYCLE);
        return cycleDate;
    }

    public int getCycleNumberForDate(Context applicationContext, Calendar calendar){
        Pair<RealmResults<Cycle>, Realm> res = DBManager.getInstance().getCycles(true, applicationContext);
        Calendar cycleDate;
        long calendarMillis = calendar.getTimeInMillis();
        for(Cycle cycle : res.first){
            cycleDate = CycleManager.getInstance().getCycleDate(applicationContext, cycle, false);
            if(cycleDate.getTimeInMillis() < calendarMillis){
                cycleDate = CycleManager.getInstance().getCycleDate(applicationContext, cycle, true);
                if(cycleDate.getTimeInMillis() > calendarMillis){
                    return cycle.getNumber();
                }
            }
        }
        res.second.close();
        return 0;
    }

    public int calculateDay(Context applicationContext, int[] time, Cycle cycle) {
        Calendar cycleDate = getCycleDate(applicationContext, cycle, false);
        Calendar date = Calendar.getInstance();
        date.set(Calendar.YEAR, time[0]);
        date.set(Calendar.MONTH, time[1]);
        date.set(Calendar.DAY_OF_MONTH, time[2]);
        date.set(Calendar.HOUR_OF_DAY, time[3]);
        date.set(Calendar.MINUTE, time[4]);
        long millisDifference = date.getTimeInMillis() - cycleDate.getTimeInMillis();
        long hoursDifference = millisDifference/1000/60/60;
        // FRA: Removed the clause for time more than 48, because we have 2 days of measure now
        if(hoursDifference < 24.0){
            return 1;
        }else{
            return 2;
        }
    }

    public void restartLastCycle(Context applicationContext) {
        Pair<Cycle, Realm> res = DBManager.getInstance().getLastCycle(applicationContext);
        Cycle currentCycle = res.first;
        Realm realm = res.second;
        DBManager.getInstance().removeDrinksForCycle(currentCycle, realm);
        DBManager.getInstance().removeLeaksForCycle(currentCycle, realm);
        DBManager.getInstance().removeNotificationsForCycle(currentCycle, realm);
        DBManager.getInstance().restartCycleDate(currentCycle, realm);
        realm.close();
    }

    public void finishCurrentCycle(Context context) {
        DBManager.getInstance().addDryToLastLeak(context, Calendar.getInstance());
        Pair<Cycle,Realm> res = DBManager.getInstance().getLastCycle(context);
        Realm realm = res.second;
        realm.beginTransaction();
        Cycle currentCycle = res.first;
        currentCycle.setFinished(true);
        realm.commitTransaction();
        realm.close();
    }


    public int getDaysPerCycle(){
        return NUM_DAYS_CYCLE;
    }

    public int getNumberOfCycles() {return NUM_CYCLES; }

    public boolean isCurrentWeekFinished(Context context){
        Calendar now = Calendar.getInstance();
        now.set(Calendar.HOUR_OF_DAY, 0);
        now.set(Calendar.MINUTE, 0);
        now.set(Calendar.SECOND, 0);
        now.set(Calendar.MILLISECOND, 0);
        long nowLong = now.getTimeInMillis();
        Calendar startTime = getCurrentCycleDate(context, false);
        startTime.set(Calendar.HOUR_OF_DAY, 0);
        startTime.set(Calendar.MINUTE, 0);
        startTime.set(Calendar.SECOND, 0);
        startTime.set(Calendar.MILLISECOND, 0);
        long startTimeLong = startTime.getTimeInMillis();
        long timeDifference = nowLong - startTimeLong;
        int days = (int) (timeDifference % MILLIS_IN_A_DAY) + 1;
        if(days >= WEEK_DAYS)
            return true;
        else
            return false;
    }

    public boolean isMeasuring(Context context){
        Cycle lastCycle = DBManager.getInstance().getCycle(context, SettingsManager.getInstance().getLastCycleNumber()).first;
        if(lastCycle != null) {
            return !lastCycle.isFinished();
        } else {
            return false;
        }
    }

    // FRA: I check every past cycle's start date and set them finished if they have to be concluded, comparing to the current time
    // Todo FRA: Check if it's not needed anymore, because now I'm already calling the method finishCurrentCycle in the NotificationsManager
    public void checkCyclesStatus(Context context) {
        Pair<RealmResults<Cycle>, Realm> res = DBManager.getInstance().getCycles(false, context);
        RealmResults<Cycle> allCycles = res.first;
        long dateNow = new Date().getTime();
        Realm realm = Realm.getInstance(context);
        realm.beginTransaction();

        /*
        // FRA: This is a more elegant solution compared to next one, but it's bugged, it throws an exception due to a bug related to modifying the realm during the use of an Iterator

        for(Cycle cycle : allCycles){
            long cycleDate = cycle.getDateLong();
            long timeDifference = dateNow - cycleDate;
            if (timeDifference > MILLIS_IN_A_DAY * CycleManager.getInstance().getDaysPerCycle()) {
                //DBManager.getInstance().finishCycle(cycle, getApplicationContext());
                cycle.setFinished(true);
            }
        }
        */

        for(int i=0; i<allCycles.size(); i++){
            Cycle c = allCycles.get(i);
            long cycleDate = c.getDateLong();
            long timeDifference = dateNow - cycleDate;
            if (timeDifference > MILLIS_IN_A_DAY * CycleManager.getInstance().getDaysPerCycle()) {
                //DBManager.getInstance().finishCycle(cycle, getApplicationContext());
                c.setFinished(true);
            }
        }

        realm.commitTransaction();
        realm.close();
        res.second.close();
    }

}