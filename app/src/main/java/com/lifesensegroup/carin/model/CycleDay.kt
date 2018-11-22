/*
 * Created by Francesco Narese on 11/06/18 09:54
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 09:54
 */

package com.lifesensegroup.carin.model

import com.lifesensegroup.carin.util.Utils

class CycleDay(val number: Int) {

    var numCoffee = 0
    var numAlcohol = 0
    var numWater = 0
    var numTea = 0
    var numCarbonated = 0
    var numNonCarbonated = 0

    var coffeeQuantity = 0
    var teaQuantity = 0
    var carbonatedQuantity = 0
    var nonCarbonatedQuantity = 0
    var waterQuantity = 0
    var alcoholQuantity = 0

    var numLeaks = 0

    //var numDroplets = 0
    //var numTrickles = 0

    fun add(drinkType: Utils.DrinkType){
        when(drinkType){
            Utils.DrinkType.Water -> numWater++
            Utils.DrinkType.Alcohol -> numAlcohol++
            Utils.DrinkType.Coffee -> numCoffee++
            Utils.DrinkType.Tea -> numTea++
            Utils.DrinkType.Carbonated -> numCarbonated++
            Utils.DrinkType.NonCarbonated -> numNonCarbonated++
        }
    }

    fun increaseQuantityOf(drinkType: Utils.DrinkType, quantity: Int){
        when(drinkType){
            Utils.DrinkType.Water -> waterQuantity += quantity
            Utils.DrinkType.Alcohol -> alcoholQuantity += quantity
            Utils.DrinkType.Coffee -> coffeeQuantity += quantity
            Utils.DrinkType.Tea -> teaQuantity += quantity
            Utils.DrinkType.Carbonated -> carbonatedQuantity += quantity
            Utils.DrinkType.NonCarbonated -> nonCarbonatedQuantity += quantity
        }
    }

    fun addLeak(){
        numLeaks++
    }

    /*
    fun add(leakType: Utils.LeakType){
        when(leakType){
            Utils.LeakType.Droplet -> numDroplets++
            Utils.LeakType.Trickle -> numTrickles++
        }
    }*/
}