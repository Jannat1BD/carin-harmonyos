package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.github.mikephil.charting.charts.ScatterChart
import com.github.mikephil.charting.data.*
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.DrinkType
import com.lifesensegroup.carin.model.DrinkChartData
import com.lifesensegroup.carin.model.MeasuringDayChart  // ✅ Use MeasuringDayChart
import com.lifesensegroup.carin.util.Utils
import kotlinx.android.synthetic.main.fragment_measuring_day.view.*
import org.joda.time.DateTime
import java.util.*

class MeasuringDayFragment(
    val dayNumber: Int,
    private val measuringDay: MeasuringDayChart  // ✅ Use MeasuringDayChart instead of MeasuringDay
) : Fragment() {

    private val drinks = measuringDay.drinks
    private val numberOfLeaks = measuringDay.numberOfLeaks  // ✅ Use numberOfLeaks instead of leaks
    private lateinit var fragmentView: View
    private lateinit var drinkChartData: MutableList<DrinkChartData>

    private val chartStartingHourDate = measuringDay.startDate?.let { Utils.getDateApproximatedToHourFrom(it) } ?: Date()
    private val chartStartingHourOffset = measuringDay.startDate?.let { DateTime(it).hourOfDay().get() * 60 } ?: 0
    private val chartPrecision = 25 * 60

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        fragmentView = inflater.inflate(R.layout.fragment_measuring_day, container, false)

        fragmentView.tvDate.text = measuringDay.startDate?.let { Utils.getStringFromDate(it, Utils.dateFormatStandardDMY) } ?: ""
        fragmentView.tvLeaksCount.text = numberOfLeaks.toString()  // ✅ Use numberOfLeaks

       // setDrinkChartData()
     //   loadDrinksDetailedInfo()
        //loadDrinksChart()

        return fragmentView
    }}

  //  private fun setDrinkChartData() {
    //    drinkChartData = mutableListOf(
          //  DrinkChartData(DrinkType.Alcohol, null, fragmentView.tvAlcoholNumber, fragmentView.tv

//))}}
