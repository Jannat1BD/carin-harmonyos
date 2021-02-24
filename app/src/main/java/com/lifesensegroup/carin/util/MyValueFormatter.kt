package com.lifesensegroup.carin.util

import com.github.mikephil.charting.components.AxisBase
import com.github.mikephil.charting.formatter.ValueFormatter

class MyValueFormatter(private val minutesOffset: Int) : ValueFormatter() {

    private val numberOfLabels = 6
    private val minutesInInterval = 25 / numberOfLabels * 60
    // TODO: Unit Test this one
    override fun getAxisLabel(value: Float, axis: AxisBase?): String {

        val time = Utils.getHoursAndMinutesFrom((value + minutesOffset).toInt())
        val hour = time.first.toString()
        val minutes = {
            if (time.second != 0) {
                time.second.toString()
            } else {
                "00"
            }
        }()

        return "$hour:$minutes"
    }
}