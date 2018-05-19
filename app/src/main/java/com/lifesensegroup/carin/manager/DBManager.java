package com.lifesensegroup.carin.manager;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.util.Log;
import android.util.Pair;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.model.App;
import com.lifesensegroup.carin.model.Cycle;
import com.lifesensegroup.carin.model.DBLog;
import com.lifesensegroup.carin.model.Drink;
import com.lifesensegroup.carin.model.Leak;
import com.lifesensegroup.carin.model.Notification;
import com.lifesensegroup.carin.model.Post;
import com.lifesensegroup.carin.util.Utils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import io.realm.Realm;
import io.realm.RealmResults;
import io.realm.Sort;
import io.realm.internal.Util;

/**
 * Created by Enric Mayas Márquez on 14/01/16.
 * Copyright (C) 2016 Zinc
 */


public class DBManager {
    private static DBManager ourInstance = new DBManager();

    public static DBManager getInstance() {
        return ourInstance;
    }

    private DBManager() {
    }

    public void addDrinkToLastCycle(Context applicationContext, String drinkTapped, int[] time, Integer quantity) {
        Realm realm;
        Cycle currentCycle;
        Pair<Cycle, Realm> results = getLastCycle(applicationContext);
        currentCycle = results.first;
        realm = results.second;
        realm.beginTransaction();
        Drink drink = realm.createObject(Drink.class);
        drink.setCycle(currentCycle);
        drink.setType(drinkTapped);
        drink.setQuantity(quantity);
        drink.setYear(time[0]);
        drink.setMonth(time[1]);
        drink.setDay(time[2]);
        drink.setHour(time[3]);
        drink.setMinute(time[4]);
        drink.setCycleDay(CycleManager.getInstance().calculateDay(applicationContext, time, currentCycle) - 1);
        currentCycle.getDrinks().add(drink);
        realm.commitTransaction();
        realm.close();
    }

    public void addLeakToLastCycle(Context applicationContext, int[] time, long millis, boolean firstDrops, int activity) {
        Realm realm;
        Cycle currentCycle;
        Pair<Cycle, Realm> results = getLastCycle(applicationContext);
        currentCycle = results.first;
        realm = results.second;
        realm.beginTransaction();
        Leak leak = realm.createObject(Leak.class);
        leak.setCycle(currentCycle);
        leak.setFirstDrops(firstDrops);
        leak.setActivity(activity);
        leak.setYear(time[0]);
        leak.setMonth(time[1]);
        leak.setDay(time[2]);
        leak.setHour(time[3]);
        leak.setMinute(time[4]);
        leak.setMillis(millis);
        leak.setCycleDay(CycleManager.getInstance().calculateDay(applicationContext, time, currentCycle) - 1);
        currentCycle.getLeaks().add(leak);
        realm.commitTransaction();
        realm.close();
    }

    public Pair<Cycle, Realm> getLastCycle(Context context) {
        Realm realm = Realm.getDefaultInstance();
        Cycle res = realm.where(Cycle.class).equalTo("number", SettingsManager.getInstance().getLastCycleNumber()).findFirst();
        return new Pair<>(res, realm);
    }

    public Cycle getCurrentCycle(Context context){
        Pair<Cycle, Realm> lastCycle = getLastCycle(context);
        if(!lastCycle.first.isFinished()){
            return lastCycle.first;
        } else {
            return null;
        }
    }

    public Cycle getLastFinishedCycle(Context context){
        Pair<RealmResults<Cycle>, Realm> res = getCycles(false, context);
        for(Cycle cycle : res.first){
            if(cycle.isFinished()){
                return cycle;
            }
        }
        return null;
    }

    public int increaseCurrentCycle(Context context) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        int currentCycle = prefs.getInt("currentCycle", 0);
        currentCycle++;
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("currentCycle", currentCycle);
        editor.apply();
        return currentCycle;
    }

    public void finishCurrentCycle(Context applicationContext) {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(applicationContext);
        int currentCycleNumber = prefs.getInt("currentCycle", 0);
        Realm realm = Realm.getDefaultInstance();
        realm.beginTransaction();
        Cycle currentCycle = realm.where(Cycle.class).equalTo("number", currentCycleNumber).findFirst();

        currentCycle.setFinished(true);
        realm.commitTransaction();
        //Toast.makeText(applicationContext, "Prefs was " + currentCycleNumber + " End Cycle " + currentCycle.getNumber() + " " + currentCycle.isFinished(), Toast.LENGTH_LONG).show();
        realm.close();
    }

    public void finishCycle(Cycle cycle, Context applicationContext) {
        Realm realm = Realm.getDefaultInstance();
        realm.beginTransaction();
        cycle.setFinished(true);
        realm.commitTransaction();
        realm.close();
    }

    public Pair<RealmResults<Cycle>, Realm> getCycles(boolean ascending, Context applicationContext) {
        Realm realm = Realm.getDefaultInstance();
        RealmResults<Cycle> res = realm.where(Cycle.class).findAll();
        if (ascending) {
            res.sort("number", Sort.ASCENDING);
        } else {
            res.sort("number", Sort.DESCENDING);
        }
        return new Pair<>(res, realm);
    }

    public Pair<RealmResults<Leak>, Realm> getLeaks(Context applicationContext) {
        Realm realm = Realm.getDefaultInstance();
        RealmResults<Leak> res = realm.where(Leak.class).findAll();
        return new Pair<>(res, realm);
    }

    public Pair<RealmResults<Drink>, Realm> getDrinks(Context applicationContext) {
        Realm realm = Realm.getDefaultInstance();
        RealmResults<Drink> res = realm.where(Drink.class).findAll();
        return new Pair<>(res, realm);
    }

    public Pair<Cycle, Realm> getCycle(Context applicationContext, int cycleNumber) {
        Realm realm = Realm.getDefaultInstance();
        Cycle cycle = realm.where(Cycle.class).equalTo("number", cycleNumber).findFirst();
        return new Pair<>(cycle, realm);
    }

    public Pair<Cycle, Realm> createCycle(int numCycle, int time[], long timeLong, Context applicationContext) {
        Realm realm = Realm.getDefaultInstance();
        realm.beginTransaction();
        Cycle newCycle = realm.createObject(Cycle.class);
        newCycle.setFinished(false);
        newCycle.setNumber(numCycle);
        newCycle.setYear(time[0]);
        newCycle.setMonth(time[1]);
        newCycle.setDay(time[2]);
        newCycle.setHour(time[3]);
        newCycle.setMinute(time[4]);
        newCycle.setDateLong(timeLong);
        realm.commitTransaction();
        return new Pair<>(newCycle, realm);
    }

    public void createPost(float quantity, Date date, String type, Context applicationContext){
        Realm realm = Realm.getDefaultInstance();
        realm.beginTransaction();
        Post newPost = realm.createObject(Post.class);
        newPost.setDate(MDLManager.getInstance().getDate(date));
        newPost.setType(type);
        newPost.setQuantity(quantity);
        realm.commitTransaction();
        realm.close();
    }

    public int getWetTimeForLeak(Leak leak){
        long oneMinute = 60*1000;
        long leakDuration = leak.getMillisEnd() - leak.getMillis();
        if (leakDuration < oneMinute){
            leakDuration = oneMinute;
        }
        return (int) leakDuration;
    }

    public void removeLeaksForCycle(Cycle cycle, Realm realm) {
        realm.beginTransaction();
        RealmResults<Leak> results = realm.where(Leak.class).findAll();
    /*    for(Leak leak : results){
            if(leak.getCycle().getNumber() == cycle.getNumber()){
                leak.removeFromRealm();
            }
        }*/
        for (int i = results.size() - 1; i >= 0; i--) {
            if (results.get(i).getCycle().getNumber() == cycle.getNumber()) {
                results.get(i).removeFromRealm();
            }
        }
        realm.commitTransaction();

    }

    public void removeDrinksForCycle(Cycle cycle, Realm realm) {
        realm.beginTransaction();
        RealmResults<Drink> results = realm.where(Drink.class).findAll();
        /*for(Drink drink : results){
            if(drink.getCycle().getNumber() == cycle.getNumber()){
                drink.removeFromRealm();
            }
        }*/
        for (int i = results.size() - 1; i >= 0; i--) {
            if (results.get(i).getCycle().getNumber() == cycle.getNumber()) {
                results.get(i).removeFromRealm();
            }
        }
        realm.commitTransaction();
    }

    public void removeNotificationsForCycle(Cycle cycle, Realm realm) {
        realm.beginTransaction();
        RealmResults<Notification> results = realm.where(Notification.class).findAll();
        /*for(Notification notification : results){
            if(notification.getCycle().getNumber() == cycle.getNumber()){
                notification.removeFromRealm();
            }
        }*/
        for (int i = results.size() - 1; i >= 0; i--) {
            if (results.get(i).getCycle().getNumber() == cycle.getNumber()) {
                results.get(i).removeFromRealm();
            }
        }
        realm.commitTransaction();
    }

    public void addNotificationToCurrentCycle(String message, int type, Context applicationContext) {
        Realm realm;
        Cycle currentCycle;
        Pair<Cycle, Realm> results = getLastCycle(applicationContext);
        currentCycle = results.first;
        realm = results.second;
        Calendar now = Calendar.getInstance();
        realm.beginTransaction();
        Notification notification = realm.createObject(Notification.class);
        notification.setCycle(currentCycle);
        notification.setMessage(message);
        notification.setTimeInMillis(now.getTimeInMillis());
        notification.setIsRead(false);
        notification.setType(type);
        notification.setYear(now.get(Calendar.YEAR));
        notification.setMonth(now.get(Calendar.MONTH));
        notification.setDay(now.get(Calendar.DAY_OF_MONTH));
        notification.setHour(now.get(Calendar.HOUR_OF_DAY));
        notification.setMinute(now.get(Calendar.MINUTE));
        currentCycle.getNotifications().add(notification);
        realm.commitTransaction();
        realm.close();
    }


    public void addGlobalNotification(String message, int type, Context applicationContext){
        Realm realm = Realm.getDefaultInstance();
        Calendar now = Calendar.getInstance();
        realm.beginTransaction();
        Notification notification = realm.createObject(Notification.class);
        notification.setMessage(message);
        notification.setTimeInMillis(now.getTimeInMillis());
        notification.setIsRead(false);
        notification.setType(type);
        notification.setYear(now.get(Calendar.YEAR));
        notification.setMonth(now.get(Calendar.MONTH));
        notification.setDay(now.get(Calendar.DAY_OF_MONTH));
        notification.setHour(now.get(Calendar.HOUR_OF_DAY));
        notification.setMinute(now.get(Calendar.MINUTE));
        realm.copyToRealm(notification);
        realm.commitTransaction();
        realm.close();
    }

    public void removeCycle(int cycleNumber, Context context){
        Realm realm = Realm.getDefaultInstance();
        Cycle cycle = realm.where(Cycle.class).equalTo("number", cycleNumber).findFirst();

        removeDrinksForCycle(cycle, realm);
        removeLeaksForCycle(cycle, realm);

        realm.beginTransaction();
        cycle.removeFromRealm();
        realm.commitTransaction();

        SettingsManager.getInstance().decreaseCycleNumber();
    }

    public String exportDataToCsv(Context applicationContext) {
        StringBuilder csv = new StringBuilder();

        //Cycles
        csv.append(applicationContext.getResources().getString(R.string.csv_labels_cycles));

        Pair<RealmResults<Cycle>, Realm> res = DBManager.getInstance().getCycles(true, applicationContext);

        for (Cycle cycle : res.first) {
            Calendar endDate = CycleManager.getInstance().getCycleDate(applicationContext, cycle, true);
            String cycleValues = cycle.getNumber() + ";" + cycle.getDay() + "/" + (cycle.getMonth() + 1) + "/" + cycle.getYear() + ";" + cycle.getHour() + ":" + cycle.getMinute() + ";" + endDate.get(Calendar.DAY_OF_MONTH) + "/" + (endDate.get(Calendar.MONTH) + 1) + "/" + endDate.get(Calendar.YEAR) + ";" + cycle.isFinished() + ";" + cycle.getLeaks().size() + ";" + cycle.getDrinks().size() + "\n";
            csv.append(cycleValues);
        }
        res.second.close();

        //Leaks
        csv.append("\n\n");
        csv.append(applicationContext.getResources().getString(R.string.csv_labels_leaks));

        int i = 1;
        Pair<RealmResults<Leak>, Realm> res2 = getLeaks(applicationContext);
        for (Leak leak : res2.first) {
            String duration = "Unfinished";
            if(leak.getMillisEnd() != 0) {
                int millis = DBManager.getInstance().getWetTimeForLeak(leak);
                if (TimeUnit.MILLISECONDS.toHours(millis) > 0) {
                    duration = String.format(Locale.ENGLISH, "%dh%dm", TimeUnit.MILLISECONDS.toHours(millis), TimeUnit.MILLISECONDS.toMinutes(millis) % 60);
                } else {
                    duration = String.format(Locale.ENGLISH, "%dm",
                            TimeUnit.MILLISECONDS.toMinutes(millis));
                }
            }
            String leakValues = i + ";" + leak.getCycle().getNumber() + ";" + leak.getDay() + "/" + (leak.getMonth() + 1) + "/" + leak.getYear() + ";" + leak.getHour() + ":" + leak.getMinute() + ";" + leak.getActivity() + ";" + leak.isFirstDrops() + ";" + duration + "\n";
            csv.append(leakValues);
            i++;
        }
        res2.second.close();

        //Drinks
        i = 1;
        csv.append("\n\n");
        csv.append(applicationContext.getResources().getString(R.string.csv_labels_drinks));
        Pair<RealmResults<Drink>, Realm> res3 = getDrinks(applicationContext);
        for (Drink drink : res3.first) {
            String drinkValues = i + ";" + drink.getCycle().getNumber() + ";" + drink.getDay() + "/" + (drink.getMonth() + 1) + "/" + drink.getYear() + ";" + drink.getHour() + ":" + drink.getMinute() + ";" + drink.getQuantity() + ";" + drink.getType() + "\n";
            csv.append(drinkValues);
            i++;
        }
        res3.second.close();

        return csv.toString();
    }

    public void restartCycleDate(Cycle cycle, Realm realm) {
        Calendar now = Calendar.getInstance();
        realm.beginTransaction();
        cycle.setYear(now.get(Calendar.YEAR));
        cycle.setMonth(now.get(Calendar.MONTH));
        cycle.setDay(now.get(Calendar.DAY_OF_MONTH));
        cycle.setHour(now.get(Calendar.HOUR_OF_DAY));
        cycle.setMinute(now.get(Calendar.MINUTE));
        cycle.setFinished(false);
        realm.commitTransaction();
    }

    public String getDailyDrinks(Context context) {
        Pair<Cycle, Realm> res = getLastCycle(context);
        Cycle currentCycle = res.first;
        int currentDay = SettingsManager.getInstance().getCycleDay();
        String message = "";
        int waterQuantity = 0;
        int coffeeQuantity = 0;
        int alcoholQuantity = 0;
        int teaQuantity = 0;
        int nonCarbonatedQuantity = 0;
        int carbonatedQuantity = 0;
        int totalQuantity = 0;
        Pair<RealmResults<Drink>, Realm> res2 = DBManager.getInstance().getDrinks(context);
        for (Drink drink : res2.first) {
            if (drink.getCycleDay() == currentDay) {
                switch (drink.getType()) {
                    case "Water":
                        totalQuantity += drink.getQuantity();
                        waterQuantity += drink.getQuantity();
                        break;
                    case "Tea":
                        totalQuantity += drink.getQuantity();
                        teaQuantity += drink.getQuantity();
                        break;
                    case "Coffee":
                        totalQuantity += drink.getQuantity();
                        coffeeQuantity += drink.getQuantity();
                        break;
                    case "Carbonated":
                        totalQuantity += drink.getQuantity();
                        carbonatedQuantity += drink.getQuantity();
                        break;
                    case "NonCarbonated":
                        totalQuantity += drink.getQuantity();
                        nonCarbonatedQuantity += drink.getQuantity();
                        break;
                    case "Alcohol":
                        totalQuantity += drink.getQuantity();
                        alcoholQuantity += drink.getQuantity();
                        break;
                    default:
                        Log.d("Drinks", "Unknow type of drink!");
                        break;
                }
            }
        }
        if(totalQuantity > 0) {
            message += (alcoholQuantity * 100) / totalQuantity + "% " + context.getString(R.string.Alcohol) + ", " + (carbonatedQuantity * 100) / totalQuantity + "% " + context.getString(R.string.carbonated) + ", " + (coffeeQuantity * 100) / totalQuantity + "% " + context.getString(R.string.coffee) + ", " + (nonCarbonatedQuantity * 100) / totalQuantity + "% " + context.getString(R.string.nonCarbonated) + ", " + (teaQuantity * 100) / totalQuantity + "% " + context.getString(R.string.tea) + ", " + (waterQuantity * 100) / totalQuantity + "% " + context.getString(R.string.water) + "." ;
        }else{
            message = "You have entered no drinks today.";
        }
        res.second.close();
        res2.second.close();
        return message;
    }

    public void readNotification(long timeInMillis, Context applicationContext) {
        Realm realm = Realm.getDefaultInstance();
        realm.beginTransaction();
        Notification notification = realm.where(Notification.class).equalTo("timeInMillis", timeInMillis).findFirst();
        notification.setIsRead(true);
        realm.commitTransaction();
        realm.close();
    }

    public Pair<String, String> getNotificationMenuContent(Context applicationContext) {
        Realm realm = Realm.getDefaultInstance();
        RealmResults<Notification> notifications = realm.where(Notification.class).findAllSorted("timeInMillis", Sort.DESCENDING);
        int count = 0;
        boolean found = false;
        String message = applicationContext.getString(R.string.noNotifications);
        for (Notification notification : notifications) {
            if (!notification.isRead()) {
                if (!found) {
                    message = notification.getMessage();
                    found = true;
                }
                count++;
            }
        }
        realm.close();
        String ret;
        if (count == 0) {
            ret = "";
        } else {
            ret = String.valueOf(count);
        }
        return new Pair<>(message, ret);
    }

    public void addDryToLastLeak(Context applicationContext, ArrayList<String> leakParams) {
        Calendar date = CycleManager.getInstance().getCurrentCycleDate(applicationContext, false);
        date.add(Calendar.HOUR_OF_DAY, Integer.valueOf(leakParams.get(0)));
        date.add(Calendar.MINUTE, Integer.valueOf(leakParams.get(1)));
        date.add(Calendar.SECOND, Integer.valueOf(leakParams.get(2)));
        addDryToLastLeak(applicationContext, date);
    }

    public void addDryToLastLeak(Context applicationContext, Calendar date) {
        Realm realm;
        Pair<Cycle, Realm> results = getLastCycle(applicationContext);
        realm = results.second;
        RealmResults<Leak> leaks = realm.where(Leak.class).findAllSorted("millis", Sort.DESCENDING);
        if (leaks.size() == 0)
        {
            return;
        }
        Leak lastLeak = leaks.first();

        if(lastLeak.getMillisEnd() != 0){
            realm.close();
            return;
        }
        realm.beginTransaction();
        Cycle currentCycle = realm.where(Cycle.class).equalTo("number", SettingsManager.getInstance().getLastCycleNumber()).findFirst();
        lastLeak.setMillisEnd(date.getTimeInMillis());
        if(lastLeak.isFirstDrops()) {
            currentCycle.setDropletWetTime(currentCycle.getDropletWetTime() + getWetTimeForLeak(lastLeak));
        }else{
            currentCycle.setTrickleWetTime(currentCycle.getTrickleWetTime() + getWetTimeForLeak(lastLeak));
        }
        realm.commitTransaction();
        realm.close();

        DBManager.getInstance().createLog("dry", 0, new Date(), "");
    }

    public int getProgressForCurrentCycle(Context context){
        Pair<Cycle, Realm> res = getLastCycle(context);
        Cycle currentCycle = res.first;
        Realm realm = res.second;
        int totalWetTime = 0;
        int currentWetTime = currentCycle.getDropletWetTime() + currentCycle.getTrickleWetTime();
        Log.d("Droplet wet time:", String.valueOf(currentCycle.getDropletWetTime()));
        Log.d("Trickle wet time:", String.valueOf(currentCycle.getTrickleWetTime()));
        Log.d("Current wet time", String.valueOf(currentWetTime));
        //Get previous cycles
        RealmResults<Cycle> previousCycles = realm.where(Cycle.class).lessThan("number", SettingsManager.getInstance().getLastCycleNumber()).findAll();
        if(previousCycles.size() == 0){
            return 0;
        }
        for (Cycle cycle : previousCycles){
            totalWetTime += cycle.getTrickleWetTime();
            totalWetTime += cycle.getDropletWetTime();
        }
        totalWetTime /= previousCycles.size();
        if(totalWetTime == 0){
            totalWetTime = 1;
        }
        int progressPercentage = 100 - (currentWetTime * 100 / totalWetTime);
        if(progressPercentage <  0){
            progressPercentage = 0;
        }
        realm.close();
        return progressPercentage;
    }

    public void updateProgressForCurrentCycle(Context context){
        Pair<Cycle, Realm> res = getLastCycle(context);
        Realm realm = res.second;
        Cycle cycle = res.first;
        realm.beginTransaction();
        cycle.setProgress(getProgressForCurrentCycle(context));
        realm.commitTransaction();
        realm.close();
    }

    public void createLog(String type, int value, Date date, String extraInfo){
        DBLog log = new DBLog(type, value, Utils.INSTANCE.getStringFromDate(date, Utils.INSTANCE.getDateFormatYMDhmz()), extraInfo);
        Realm realm = Realm.getDefaultInstance();
        realm.beginTransaction();
        realm.copyToRealm(log);
        realm.commitTransaction();
    }

    public void deleteAllLogs(){
        Realm realm;
        realm = Realm.getDefaultInstance();
        final RealmResults<DBLog> logs = realm.where(DBLog.class).findAll();
        realm.beginTransaction();
        logs.clear();
        realm.commitTransaction();
        realm.close();
        /*
        realm.beginTransaction();
        for(DBLog log : logs){
            log.removeFromRealm();
        }
        realm.commitTransaction();
        realm.close();
        */
    }

}