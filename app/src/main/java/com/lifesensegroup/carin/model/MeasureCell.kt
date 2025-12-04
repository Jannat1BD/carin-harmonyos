package com.lifesensegroup.carin.model

import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.ScatterData
import com.lifesensegroup.carin.manager.CycleManager
import com.lifesensegroup.carin.util.Utils

class MeasureCell {

    var cycleNumber: Int? = null
    private var numLeaks: Int = 0

    var drinksData: BarData? = null
    var leaksData: ScatterData? = null
    var activityData: ScatterData? = null
    var cycleDays: ArrayList<CycleDay>? = null

    init {
        cycleDays = ArrayList()
        val days = CycleManager.Companion.DAYS_PER_CYCLE  // Fully qualified
        for (i in 1..days) {
            cycleDays!!.add(CycleDay(i))
        }
    }

    fun addLeak() {
        numLeaks++
    }

    fun getLeaksNumber(): Int {
        return numLeaks
    }
}
