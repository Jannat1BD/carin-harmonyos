package com.lifesensegroup.carin.model;

import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.ScatterData;
import com.lifesensegroup.carin.manager.CycleManager;

import java.util.ArrayList;

/**
 * Created by Enric Mayas Márquez on 26/01/16.
 * Copyright (C) 2016 Zinc
 */
public class MeasureCell {
    private int cycleNumber;
    private int numLeaks;
    //// FRA: Added this to increase the number of the specific type of leak
    private int numDroplets;
    private int numTrickles;
    ////
    private BarData drinksData;
    private ScatterData leaksData;
    private ScatterData activityData;
    private ArrayList<CycleDay> cycleDays;


    public MeasureCell() {
        cycleDays = new ArrayList<>();
        // FRA: Changed counter limit from 3 to variable
        for(int i = 0; i < CycleManager.getInstance().getDaysPerCycle(); i++) cycleDays.add(new CycleDay());
    }

    public ScatterData getActivityData() {
        return activityData;
    }

    public void setActivityData(ScatterData activityData) {
        this.activityData = activityData;
    }

    public int getCycleNumber() {
        return cycleNumber;
    }

    public void setCycleNumber(int cycleNumber) {
        this.cycleNumber = cycleNumber;
    }

    public ArrayList<CycleDay> getCycleDays() {
        return cycleDays;
    }

    public void setCycleDays(ArrayList<CycleDay> cycleDays) {
        this.cycleDays = cycleDays;
    }

    public BarData getDrinksData() {
        return drinksData;
    }

    public void setDrinksData(BarData drinksData) {
        this.drinksData = drinksData;
    }

    public ScatterData getLeaksData() {
        return leaksData;
    }

    public void setLeaksData(ScatterData leaksData) {
        this.leaksData = leaksData;
    }

    public int getNumLeaks() {
        return numLeaks;
    }

    public void setNumLeaks(int numLeaks) {
        this.numLeaks = numLeaks;
    }

    public void increaseNumLeaks(){
        numLeaks++;
    }

    public int getNumDroplets() {
        return numDroplets;
    }

    public void setNumDroplets(int numDroplets) {
        this.numDroplets = numDroplets;
    }

    public void increaseNumDroplets(){numDroplets++;}

    public int getNumTrickles() {
        return numTrickles;
    }

    public void setNumTrickles(int numTrickles) {
        this.numTrickles = numTrickles;
    }

    public void increaseNumTrickles(){numTrickles++;}
}


