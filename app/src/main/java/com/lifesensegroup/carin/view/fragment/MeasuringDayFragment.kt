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

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentMeasuringDayBinding.inflate(inflater, container, false)

        binding.tvDate.text = measuringDay.startDate?.let { Utils.getStringFromDate(it, Utils.dateFormatStandardDMY) } ?: ""
        binding.tvLeaksCount.text = numberOfLeaks.toString()

        // TODO: Implement chart setup and drink data using binding, e.g. binding.tvAlcoholNumber etc.

        return binding.root
    }
}
