package com.lifesensegroup.carin.adapter

import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentStatePagerAdapter

<<<<<<< HEAD
class QuestionsPagerAdapter(fragmentManager: FragmentManager, private val questionsArray: ArrayList<Any>) : FragmentPagerAdapter(fragmentManager) {
=======
class QuestionsPagerAdapter(fragmentManager: FragmentManager, private val questionsArray: List<Any>) : FragmentStatePagerAdapter(fragmentManager) {
>>>>>>> 6aa85bebee2eda9fe401e6851a7857d54b620465

    override fun getItem(position: Int): Fragment {
        return questionsArray[position] as Fragment
    }

    override fun getCount(): Int {
        return questionsArray.size
    }
}