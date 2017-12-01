package com.lifesensegroup.carin.model;

import io.realm.RealmObject;

/**
 * Created by Enric Mayas Márquez on 13/01/16.
 * Copyright (C) 2016 Zinc
 */
public class Leak extends RealmObject {
    private int activity;
    private boolean firstDrops;
    private int hour;
    private int minute;
    private int day;
    private int month;
    private int year;
    private Cycle cycle;
    private int cycleDay;
    private long millis;
    private long millisEnd = 0;

    public long getMillis() {
        return millis;
    }

    public void setMillis(long millis) {
        this.millis = millis;
    }

    public long getMillisEnd() {
        return millisEnd;
    }

    public void setMillisEnd(long millisEnd) {
        this.millisEnd = millisEnd;
    }

    public int getActivity() {
        return activity;
    }

    public void setActivity(int activity) {
        this.activity = activity;
    }

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public int getHour() {
        return hour;
    }

    public void setHour(int hour) {
        this.hour = hour;
    }

    public int getMinute() {
        return minute;
    }

    public void setMinute(int minute) {
        this.minute = minute;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public boolean isFirstDrops() {
        return firstDrops;
    }

    public void setFirstDrops(boolean firstDrops) {
        this.firstDrops = firstDrops;
    }

    public Cycle getCycle() {
        return cycle;
    }

    public void setCycle(Cycle cycle) {
        this.cycle = cycle;
    }

    public int getCycleDay() {
        return cycleDay;
    }

    public void setCycleDay(int cycleDay) {
        this.cycleDay = cycleDay;
    }
}
