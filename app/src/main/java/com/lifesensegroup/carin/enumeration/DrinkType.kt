package com.lifesensegroup.carin.enumeration

import androidx.annotation.StringRes
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.App

enum class DrinkType(@StringRes private val stringRes: Int) {
    Water(R.string.water),
    Alcohol(R.string.alcohol),
    Coffee(R.string.coffee),
    Tea(R.string.tea),
    Carbonated(R.string.carbonated),
    NonCarbonated(R.string.non_carbonated);

    fun getName() : String {
        return App.context().resources.getString(this.stringRes)
    }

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