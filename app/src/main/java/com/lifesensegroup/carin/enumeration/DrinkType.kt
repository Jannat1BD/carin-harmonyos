package com.lifesensegroup.carin.enumeration

import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.App

enum class DrinkType {
    Water,
    Alcohol,
    Coffee,
    Tea,
    Carbonated,
    NonCarbonated;


    fun getColor() : Int {
        return when (this) {
            Water -> App.context().resources.getColor(R.color.water)
            Alcohol -> App.context().resources.getColor(R.color.alcohol)
            Coffee -> App.context().resources.getColor(R.color.coffee)
            Tea -> App.context().resources.getColor(R.color.tea)
            Carbonated -> App.context().resources.getColor(R.color.carbonated)
            NonCarbonated -> App.context().resources.getColor(R.color.non_carbonated)
        }
    }

    companion object {
        fun from(value: String) = values().first { it.name == value }
    }
}