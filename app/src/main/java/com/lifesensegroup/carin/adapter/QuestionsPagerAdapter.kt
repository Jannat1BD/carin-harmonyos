package com.lifesensegroup.carin.adapter

import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentPagerAdapter

class QuestionsPagerAdapter(fragmentManager: FragmentManager, private val questionsArray: ArrayList<Any>) : FragmentPagerAdapter(fragmentManager) {

    override fun getItem(position: Int): Fragment {
        return questionsArray[position] as Fragment
    }

    override fun getCount(): Int {
        return questionsArray.size
    }
}