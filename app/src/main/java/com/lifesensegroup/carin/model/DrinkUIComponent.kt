package com.lifesensegroup.carin.model

import androidx.annotation.DrawableRes
import com.lifesensegroup.carin.enumeration.DrinkType

data class DrinkUIComponent(val type: DrinkType, @DrawableRes val imageRes: Int)