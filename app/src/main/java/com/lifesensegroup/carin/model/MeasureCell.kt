/*
 * Created by Francesco Narese on 11/06/18 14:25
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 14:25
 */

package com.lifesensegroup.carin.model

import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.ScatterData
import com.lifesensegroup.carin.manager.CycleManager
import com.lifesensegroup.carin.util.Utils

class MeasureCell {

    var cycleNumber: Int? = null
    //var numDroplets: Int = 0
    //var numTrickles: Int = 0
    private var numLeaks: Int = 0

    var drinksData: BarData? = null
    var leaksData: ScatterData? = null
    var activityData: ScatterData? = null
    var cycleDays: ArrayList<CycleDay>? = null

    init {
        cycleDays = ArrayList()
        val days = CycleManager.DAYS_PER_CYCLE
        for (i in 1..days){
            cycleDays!!.add(CycleDay(i))
        }
    }

    fun addLeak(){
        numLeaks++
    }

    /*
    fun add(leakType: Utils.LeakType){
        when(leakType){
            Utils.LeakType.Droplet -> numDroplets++
            Utils.LeakType.Trickle -> numTrickles++
        }
    }*/

    fun getLeaksNumber() : Int {
        return numLeaks
    }

    /*
    fun getNumLeaks() : Int {
        return numDroplets + numTrickles
    }*/
}