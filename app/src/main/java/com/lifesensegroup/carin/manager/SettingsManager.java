package com.lifesensegroup.carin.manager;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

/**
 * Created by Enric Mayas Márquez on 25/01/16.
 * Copyright (C) 2016 Zinc
 */
//TODO Make sure only this class is used for SharedPreferences
public class SettingsManager {
    private static SettingsManager ourInstance = new SettingsManager();

    public static SettingsManager getInstance() {
        return ourInstance;
    }

    private SettingsManager() {}

    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;

    public boolean arePrefsInitialized(){
        if(prefs != null)
            return true;
        else
            return false;
    }

    @SuppressLint("CommitPrefEdits")
    public void initPrefs(Context applicationContext){
        prefs = PreferenceManager.getDefaultSharedPreferences(applicationContext);
        editor = prefs.edit();
    }

    public boolean isBuildingLeak() {
        return prefs.getBoolean("buildingLeak", false);
    }

    public void setBuildingLeak(boolean buildingLeak) {
        editor.putBoolean("buildingLeak", buildingLeak);
        editor.commit();
    }

    public boolean isBuildingDry() {
        return prefs.getBoolean("buildingDry", false);
    }

    public void setBuildingDry(boolean buildingDry) {
        editor.putBoolean("buildingDry", buildingDry);
        editor.commit();
    }

    public void increaseExpectedEvent(int increase){
        editor.putInt("expectedEvent", prefs.getInt("expectedEvent", 1) + increase);
        editor.commit();
    }

    public void setSensorName(String sensorName){
        editor.putString("sensorName", sensorName);
        editor.commit();
    }

    public String getSensorName(){
        return prefs.getString("sensorName", "");
    }

    public void setSensorAddress(String sensorAddress){
        editor.putString("sensorAddress", sensorAddress);
        editor.commit();
    }

    public String getSensorAddress(){
        return prefs.getString("sensorAddress", "");
    }

    public int getLastCycleNumber(){
        return prefs.getInt("lastCycleNumber", 0);
    }

    public void increaseCycleNumber(){
        editor.putInt("lastCycleNumber", getLastCycleNumber() + 1);
        editor.commit();
    }

    public void decreaseCycleNumber(){
        editor.putInt("lastCycleNumber", getLastCycleNumber() - 1);
        editor.commit();
    }

    public void setNotificationsFilter(int filter){
        editor.putInt("notificationsFilter", filter);
        editor.commit();
    }

    public int getNotificationsFilter(){
        return prefs.getInt("notificationsFilter", NotificationsManager.ALL_NOTIFICATIONS);
    }

    public String getEmail(){
        return prefs.getString("email", "");
    }

    public String getName(){
        return prefs.getString("tvName", "");
    }

    public void setName(String name){
        editor.putString("tvName", name);
        editor.commit();
    }

    public void setEmail(String email){
        editor.putString("email", email);
        editor.commit();
    }

    public void setCycleDay(int cycleDay){
        editor.putInt("cycleDay", cycleDay);
        editor.commit();
    }

    public int getCycleDay(){
        return prefs.getInt("cycleDay", 1);
    }


    public void setNextCycleMillis(long timeInMillis){
        editor.putLong("nextCycleMillis", timeInMillis);
        editor.commit();
    }

    public long getNextCycleMillis(){
        return prefs.getLong("nextCycleMillis", 0);
    }


    public boolean isFirstUse(){
        return prefs.getBoolean("firstUse", true);
    }

    public void setFirstUse(boolean firstUse){
        editor.putBoolean("firstUse", firstUse);
        editor.commit();
    }

    public boolean isSensorEverLinked(){
        return prefs.getBoolean("sensorEverLinked", false);
    }

    public void setSensorEverLinked(boolean sensorEverLinked){
        editor.putBoolean("sensorEverLinked", sensorEverLinked);
        editor.commit();
    }

    public String getPassword(){
        return prefs.getString("password", "");
    }

    public void setPassword(String password) {
        editor.putString("password", password);
        editor.commit();
    }

    public boolean isExpectingDry() {
        return prefs.getBoolean("expectingDry", false);
    }

    public void setExpectingDry(boolean expectingDry) {
        editor.putBoolean("expectingDry", expectingDry);
        editor.commit();
    }

    public int getFirstStartDateYear(){
        return prefs.getInt("firstStartYear", -1);
    }

    public int getFirstStartDateMonth(){
        return prefs.getInt("firstStartMonth", -1);
    }

    public int getFirstStartDateDay(){
        return prefs.getInt("firstStartDay", -1);
    }

    public void setEverMeasured(boolean everMeasured){
        editor.putBoolean("hasEverMeasured", everMeasured);
        editor.commit();
    }

    public boolean hasEverMeasured(){
        return prefs.getBoolean("hasEverMeasured", false);
    }

    public void setEverConnectedSensor(boolean everConnectedSensor){
        editor.putBoolean("hasEverConnectedSensor", everConnectedSensor);
        editor.commit();
    }

    public boolean hasEverConnectedSensor(){return prefs.getBoolean("hasEverConnectedSensor", false);}

}
