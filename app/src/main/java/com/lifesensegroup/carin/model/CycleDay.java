package com.lifesensegroup.carin.model;

/**
 * Created by Enric Mayas Márquez on 29/01/16.
 * Copyright (C) 2016 Zinc
 */
public class CycleDay {
    private int numWater;
    private int numAlcohol;
    private int numCoffee;
    private int numTea;
    private int numCarbonated;
    private int numNonCarbonated;
    private int coffeeQuantity;
    private int teaQuantity;
    private int carbonatedQuantity;
    private int alcoholQuantity;
    private int nonCarbonatedQuantity;
    private int waterQuantity;
    private int numFullLeaks;
    private int numFirstDrops;

    public CycleDay() {
        numCoffee = 0;
        numAlcohol = 0;
        numWater = 0;
        numTea = 0;
        numCarbonated = 0;
        numNonCarbonated = 0;
        coffeeQuantity = 0;
        teaQuantity = 0;
        carbonatedQuantity = 0;
        nonCarbonatedQuantity = 0;
        waterQuantity = 0;
        alcoholQuantity = 0;
        numFirstDrops = 0;
        numFullLeaks = 0;
    }

    public int getAlcoholQuantity() {
        return alcoholQuantity;
    }

    public void setAlcoholQuantity(int alcoholQuantity) {
        this.alcoholQuantity = alcoholQuantity;
    }

    public int getCarbonatedQuantity() {
        return carbonatedQuantity;
    }

    public void setCarbonatedQuantity(int carbonatedQuantity) {
        this.carbonatedQuantity = carbonatedQuantity;
    }

    public int getCoffeeQuantity() {
        return coffeeQuantity;
    }

    public void setCoffeeQuantity(int coffeeQuantity) {
        this.coffeeQuantity = coffeeQuantity;
    }

    public int getNonCarbonatedQuantity() {
        return nonCarbonatedQuantity;
    }

    public void setNonCarbonatedQuantity(int nonCarbonatedQuantity) {
        this.nonCarbonatedQuantity = nonCarbonatedQuantity;
    }

    public int getNumAlcohol() {
        return numAlcohol;
    }

    public void setNumAlcohol(int numAlcohol) {
        this.numAlcohol = numAlcohol;
    }

    public int getNumCarbonated() {
        return numCarbonated;
    }

    public void setNumCarbonated(int numCarbonated) {
        this.numCarbonated = numCarbonated;
    }

    public int getNumCoffee() {
        return numCoffee;
    }

    public void setNumCoffee(int numCoffee) {
        this.numCoffee = numCoffee;
    }

    public int getNumNonCarbonated() {
        return numNonCarbonated;
    }

    public void setNumNonCarbonated(int numNonCarbonated) {
        this.numNonCarbonated = numNonCarbonated;
    }

    public int getNumTea() {
        return numTea;
    }

    public void setNumTea(int numTea) {
        this.numTea = numTea;
    }

    public int getNumWater() {
        return numWater;
    }

    public void setNumWater(int numWater) {
        this.numWater = numWater;
    }

    public int getTeaQuantity() {
        return teaQuantity;
    }

    public void setTeaQuantity(int teaQuantity) {
        this.teaQuantity = teaQuantity;
    }

    public int getWaterQuantity() {
        return waterQuantity;
    }

    public void setWaterQuantity(int waterQuantity) {
        this.waterQuantity = waterQuantity;
    }

    public void increaseAlcoholQuantity(int alcoholQuantity) {
        this.alcoholQuantity += alcoholQuantity;
    }

    public void increaseWaterQuantity(int waterQuantity) {
        this.waterQuantity += waterQuantity;
    }

    public void increaseTeaQuantity(int teaQuantity) {
        this.teaQuantity += teaQuantity;
    }

    public void increaseCarbonatedQuantity(int carbonatedQuantity) {
        this.carbonatedQuantity += carbonatedQuantity;
    }

    public void increaseNonCarbonatedQuantity(int nonCarbonatedQuantity) {
        this.nonCarbonatedQuantity += nonCarbonatedQuantity;
    }

    public void increaseCoffeeQuantity(int coffeeQuantity) {
        this.coffeeQuantity += coffeeQuantity;
    }

    public void increaseNumWater(){
        numWater ++;
    }

    public void increaseNumCoffee(){
        numCoffee ++;
    }

    public void increaseNumCarbonated(){
        numCarbonated ++;
    }

    public void increaseNumNonCarbonated(){
        numNonCarbonated ++;
    }

    public void increaseNumAlcohol(){
        numAlcohol ++;
    }

    public void increaseNumTea(){
        numTea ++;
    }

    public void increaseNumFirstDrops(){ numFirstDrops++; }

    public void increaseNumFullLeaks(){
        numFullLeaks++;
    }

    public int getNumFirstDrops() {
        return numFirstDrops;
    }

    public int getNumFullLeaks() {
        return numFullLeaks;
    }
}
