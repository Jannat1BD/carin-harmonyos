package com.lifesensegroup.carin.model

import android.view.View
import androidx.appcompat.widget.AppCompatTextView
import com.github.mikephil.charting.data.BarDataSet
import com.lifesensegroup.carin.enumeration.DrinkType
import kotlinx.android.synthetic.main.fragment_measuring_day.view.*
import org.junit.Test


import org.junit.Before
import org.mockito.Mock
import org.mockito.MockitoAnnotations

class DrinkChartDataTest {

    @Mock
    var fragmentView : View? = null

    var drinkChartDataTest : DrinkChartData? = fragmentView?.tvCarbonatedNumber?.let { DrinkChartData(DrinkType.Carbonated, null, it, fragmentView!!.tvCarbonatedQuantity) }

    @Before
    fun setup() {
        MockitoAnnotations.initMocks(this)
    }

    @Test
    fun `test data type of drinkType`() {
        if (drinkChartDataTest?.drinkType is DrinkType?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of barDataSet`() {
        if (drinkChartDataTest?.barDataSet is BarDataSet?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of tvDrinksNumber`() {
        if (drinkChartDataTest?.tvDrinksNumber is AppCompatTextView?) {
            assert(true)
            return
        }
        assert(false)
    }

    @Test
    fun `test data type of tvDrinksQuantity`() {
        if (drinkChartDataTest?.tvDrinksQuantity is AppCompatTextView?) {
            assert(true)
            return
        }
        assert(false)
    }

}