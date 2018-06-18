package com.lifesensegroup.carin.manager;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import com.lifesensegroup.carin.util.Utils;

import java.util.Date;
import java.util.UUID;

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

    public void setExpectedEvent(int expectedEvent){
        editor.putInt("expectedEvent", expectedEvent);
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
        // FRA: I set ALL_NOTIFICATIONS value as default
        // Don't use that reference, just the raw number
        return prefs.getInt("notificationsFilter", 2);
    }

    public String getEmail(){
        return prefs.getString("email", "");
    }

    public void setEmail(String email){
        editor.putString("email", email);
        editor.commit();
    }

    public String getName(){
        return prefs.getString("tvName", "");
    }

    public void setName(String name){
        editor.putString("tvName", name);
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

    public void setEverMeasured(boolean everMeasured){
        editor.putBoolean("hasEverMeasured", everMeasured);
        editor.commit();
    }

    public boolean hasEverMeasured(){
        return prefs.getBoolean("hasEverMeasured", false);
    }

    public void hasDoneFirstConfiguration(boolean hasDoneFirstConfiguration){
        editor.putBoolean("hasDoneFirstConfiguration", hasDoneFirstConfiguration);
        editor.commit();
    }

    public boolean hasDoneFirstConfiguration(){
        return prefs.getBoolean("hasDoneFirstConfiguration", false);
    }

    public void setUUID(String uuid){
        editor.putString("uuid", uuid);
        editor.commit();
    }

    public String getUUID(){
        return prefs.getString("uuid", "");
    }

    public void setLastTimeDidSendLogs(Date date){
        editor.putString("lastTimeDidSendLogs", Utils.INSTANCE.getStringFromDate(date, Utils.INSTANCE.getDateFormatYMDhmz()));
        editor.commit();
    }

    public Date getLastTimeDidSendLogs(){
        String dateString = prefs.getString("lastTimeDidSendLogs", null);
        if(dateString == null){
            return null;
        } else {
            return Utils.INSTANCE.getDateFromString(dateString, Utils.INSTANCE.getDateFormatYMDhmz());
        }
    }

    public void didSentAppInstalledLog(boolean didSentAppInstalledLog){
        editor.putBoolean("didSentAppInstalledLog", didSentAppInstalledLog);
        editor.commit();
    }

    public boolean didSentAppInstalledLog(){
        return prefs.getBoolean("didSentAppInstalledLog", false);
    }

    public void setLastSavedAppBuild(int lastSavedAppBuild){
        editor.putInt("lastSavedAppBuild", lastSavedAppBuild);
        editor.commit();
    }

    public int getLastSavedAppBuild(){
        return prefs.getInt("lastSavedAppBuild", 0);
    }

    public void setFavouriteLiquidVolumeUnit(int volumeUnit){
        editor.putInt("favouriteVolumeUnit", volumeUnit);
        editor.commit();
    }

    public int getFavouriteLiquidVolumeUnit(){
        return prefs.getInt("favouriteVolumeUnit", 0);
    }

}
