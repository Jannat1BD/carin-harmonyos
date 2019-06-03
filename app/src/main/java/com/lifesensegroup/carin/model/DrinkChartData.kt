package com.lifesensegroup.carin.model

import androidx.appcompat.widget.AppCompatTextView
import com.github.mikephil.charting.data.BarDataSet
import com.lifesensegroup.carin.enumeration.DrinkType

data class DrinkChartData(val drinkType: DrinkType, var barDataSet: BarDataSet?, val tvDrinksNumber: AppCompatTextView, val tvDrinksQuantity: AppCompatTextView)