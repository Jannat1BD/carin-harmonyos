package com.lifesensegroup.carin.view

import com.github.mikephil.charting.formatter.XAxisValueFormatter
import com.github.mikephil.charting.utils.ViewPortHandler

class CustomAxisFormatter(private val offset: Int) : XAxisValueFormatter {

    override fun getXValue(original: String?, index: Int, viewPortHandler: ViewPortHandler?): String {

        var ret: Int

        val amPm = if ((index + offset) % 96 > 48) "am" else "pm"

        ret = if (index == 0) {
            offset / 4 % 12
        } else if (index % 48 == 0) {
            offset / 4 % 12
        } else if (index % 24 == 0) {
            (offset / 4 + 6) % 12
        } else {
            return ""
        }

        if (ret == 0) {
            ret = 12
        }

        return ret.toString() + amPm
    }
}