package com.lifesensegroup.carin.util

import android.support.v4.app.Fragment
import com.lifesensegroup.carin.view.fragment.Question1
import com.lifesensegroup.carin.view.fragment.Question2
import com.lifesensegroup.carin.view.fragment.Question3

enum class Question(var settingsValue: String) {
    //SensorType("sensorTypeQuestion"),
    Birthday("birthdayQuestion"),
    //Country("countryQuestion"),
    Weight("weightQuestion"),
    LeakPeriod("leakPeriodQuestion");

    fun getFragment() : Fragment {
        when (this){
            //SensorType -> return null
            Birthday -> return Question1()
            //Country -> return null
            Weight -> return Question2()
            LeakPeriod -> return Question3()
        }
    }
}