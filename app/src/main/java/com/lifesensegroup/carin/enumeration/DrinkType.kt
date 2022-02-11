package com.lifesensegroup.carin.enumeration

import androidx.annotation.ColorRes
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.Appl

enum class DrinkType(@ColorRes val colour: Int) { // Valentin, 22.02.2021: Changed colour from private part on this line
    Water(R.color.water),
    Alcohol(R.color.alcohol),
    Coffee(R.color.coffee),
    Tea(R.color.tea),
    Carbonated(R.color.carbonated),
    NonCarbonated(R.color.non_carbonated);


    fun getColor() : Int {
        return Appl.context().resources.getColor(colour)
    }

    companion object {
        fun from(value: String) = values().first { it.name == value }
    }
}