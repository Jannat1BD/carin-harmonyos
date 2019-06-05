package com.lifesensegroup.carin.util

import com.github.mikephil.charting.components.AxisBase
import com.github.mikephil.charting.formatter.ValueFormatter

class MyValueFormatter(private val offset: Int) : ValueFormatter() {

    override fun getAxisLabel(value: Float, axis: AxisBase?): String {



        var ret: Int

        //val amPm = if ((value + offset) % 96 < 48) "am" else "pm"

        ret = when {
            (value == 0f) || (value % 48 == 0f) -> offset / 4// % 12
            (value % 24 == 0f) -> (offset / 4 + 6)// % 12
            else -> return ""
        }

        if (ret == 0) {
            ret = 12
        }

        return ret.toString()// + amPm
    }
}