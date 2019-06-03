package com.lifesensegroup.carin.model

import com.lifesensegroup.carin.enumeration.DrinkType
import java.util.*

data class DrinkChartComponent(val drinkType: DrinkType, var quantity: Int, var date: Date?)