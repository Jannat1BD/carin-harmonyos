package com.lifesensegroup.carin.adapter

import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentStatePagerAdapter

class QuestionsPagerAdapter(fragmentManager: FragmentManager, private val questionsArray: List<Any>) : FragmentStatePagerAdapter(fragmentManager) {


    override fun getItem(position: Int): Fragment {
        return questionsArray[position] as Fragment
    }

    override fun getCount(): Int {
        return questionsArray.size
    }
}