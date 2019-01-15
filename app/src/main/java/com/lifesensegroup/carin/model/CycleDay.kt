/*
 * Created by Francesco Narese on 11/06/18 09:54
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 09:54
 */

package com.lifesensegroup.carin.model

import com.lifesensegroup.carin.enumeration.DrinkType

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

    fun add(drinkType: DrinkType){
        when(drinkType){
            DrinkType.Water -> numWater++
            DrinkType.Alcohol -> numAlcohol++
            DrinkType.Coffee -> numCoffee++
            DrinkType.Tea -> numTea++
            DrinkType.Carbonated -> numCarbonated++
            DrinkType.NonCarbonated -> numNonCarbonated++
        }
    }

    fun increaseQuantityOf(drinkType: DrinkType, quantity: Int){
        when(drinkType){
            DrinkType.Water -> waterQuantity += quantity
            DrinkType.Alcohol -> alcoholQuantity += quantity
            DrinkType.Coffee -> coffeeQuantity += quantity
            DrinkType.Tea -> teaQuantity += quantity
            DrinkType.Carbonated -> carbonatedQuantity += quantity
            DrinkType.NonCarbonated -> nonCarbonatedQuantity += quantity
        }
    }

    fun addLeak(){
        numLeaks++
    }
}