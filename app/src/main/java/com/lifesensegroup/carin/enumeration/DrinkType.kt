package com.lifesensegroup.carin.enumeration

import androidx.annotation.ColorRes
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.App

enum class DrinkType(@ColorRes private val colour: Int) {
    Water(R.color.water),
    Alcohol(R.color.alcohol),
    Coffee(R.color.coffee),
    Tea(R.color.tea),
    Carbonated(R.color.carbonated),
    NonCarbonated(R.color.non_carbonated);


    fun getColor() : Int {
        return App.context().resources.getColor(colour)
    }

    companion object {
        fun from(value: String) = values().first { it.name == value }
    }
}