package com.lifesensegroup.carin.interfaces

import com.lifesensegroup.carin.enumeration.SensorUpdateResult

interface UpdateAlert {
    fun onProgressChanged(newValue: Int)
    fun dismissWith(result: SensorUpdateResult?)
}