package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.lifesensegroup.carin.databinding.FragmentMeasuringDayBinding
import com.lifesensegroup.carin.model.DrinkChartData
import com.lifesensegroup.carin.model.MeasuringDayChart
import com.lifesensegroup.carin.util.Utils
import org.joda.time.DateTime
import java.util.*
import com.lifesensegroup.carin.enumeration.DrinkType


class MeasuringDayFragment(
    val dayNumber: Int,
    private val measuringDay: MeasuringDayChart
) : Fragment() {

    private lateinit var binding: FragmentMeasuringDayBinding
    private val drinks = measuringDay.drinks
    private val numberOfLeaks = measuringDay.numberOfLeaks
    private lateinit var drinkChartData: MutableList<DrinkChartData>

    private val chartStartingHourDate = measuringDay.startDate?.let { Utils.getDateApproximatedToHourFrom(it) } ?: Date()
    private val chartStartingHourOffset = measuringDay.startDate?.let { DateTime(it).hourOfDay().get() * 60 } ?: 0
    private val chartPrecision = 25 * 60

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentMeasuringDayBinding.inflate(inflater, container, false)

        binding.tvDate.text = measuringDay.startDate?.let { Utils.getStringFromDate(it, Utils.dateFormatStandardDMY) } ?: ""
        binding.tvLeaksCount.text = numberOfLeaks.toString()

        val waterAmount = drinks.filter { it.drinkType == DrinkType.Water }.sumOf { it.quantity ?: 0 }
        binding.tvWaterNumber.text = drinks.filter { it.drinkType == DrinkType.Water }.size.toString()
        binding.tvWaterQuantity.text = waterAmount.toString()
        val coffeeAmount = drinks.filter { it.drinkType == DrinkType.Coffee }.sumOf { it.quantity ?: 0 }
        binding.tvCoffeeNumber.text = drinks.filter { it.drinkType == DrinkType.Coffee }.size.toString()
        binding.tvCoffeeQuantity.text = coffeeAmount.toString()

        val teaAmount = drinks.filter { it.drinkType == DrinkType.Tea }.sumOf { it.quantity ?: 0 }
        binding.tvTeaNumber.text = drinks.filter { it.drinkType == DrinkType.Tea }.size.toString()
        binding.tvTeaQuantity.text = teaAmount.toString()

        val carbonatedAmount = drinks.filter { it.drinkType == DrinkType.Carbonated }.sumOf { it.quantity ?: 0 }
        binding.tvCarbonatedNumber.text = drinks.filter { it.drinkType == DrinkType.Carbonated }.size.toString()
        binding.tvCarbonatedQuantity.text = carbonatedAmount.toString()

        val alcoholAmount = drinks.filter { it.drinkType == DrinkType.Alcohol }.sumOf { it.quantity ?: 0 }
        binding.tvAlcoholNumber.text = drinks.filter { it.drinkType == DrinkType.Alcohol }.size.toString()
        binding.tvAlcoholQuantity.text = alcoholAmount.toString()

        val nonCarbonatedAmount = drinks.filter { it.drinkType == DrinkType.NonCarbonated }.sumOf { it.quantity ?: 0 }
        binding.tvNonCarbonatedNumber.text = drinks.filter { it.drinkType == DrinkType.NonCarbonated }.size.toString()
        binding.tvNonCarbonatedQuantity.text = nonCarbonatedAmount.toString()



        return binding.root
    }

}
