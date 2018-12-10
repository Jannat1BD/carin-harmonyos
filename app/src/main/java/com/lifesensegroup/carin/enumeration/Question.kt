package com.lifesensegroup.carin.enumeration

import android.support.v4.app.Fragment
import com.lifesensegroup.carin.view.fragment.*

enum class Question(val settingsValue: String) {
    SensorType("sensorTypeQuestion"),
    Birthday("birthdayQuestion"),
    Country("countryQuestion"),
    Weight("weightQuestion"),
    LeakPeriod("leakPeriodQuestion");

    fun getFragment() : Fragment {
        when (this){
            SensorType -> return SensorTypeQuestionFragment()
            Birthday -> return BirthdayQuestionFragment()
            Country -> return CountryQuestionFragment()
            Weight -> return WeightQuestionFragment()
            LeakPeriod -> return LeakPeriodQuestionFragment()
        }
    }
}