package com.lifesensegroup.carin.util

import android.support.v4.app.Fragment
import com.lifesensegroup.carin.view.fragment.BirthdayQuestionFragment
import com.lifesensegroup.carin.view.fragment.WeightQuestionFragment
import com.lifesensegroup.carin.view.fragment.LeakPeriodQuestionFragment

enum class Question(var settingsValue: String) {
    //SensorType("sensorTypeQuestion"),
    Birthday("birthdayQuestion"),
    //Country("countryQuestion"),
    Weight("weightQuestion"),
    LeakPeriod("leakPeriodQuestion");

    fun getFragment() : Fragment {
        when (this){
            //SensorType -> return null
            Birthday -> return BirthdayQuestionFragment()
            //Country -> return null
            Weight -> return WeightQuestionFragment()
            LeakPeriod -> return LeakPeriodQuestionFragment()
        }
    }
}