package com.lifesensegroup.carin.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentStatePagerAdapter

class QuestionsPagerAdapter(fragmentManager: FragmentManager, private val questionsArray: List<Any>) : FragmentStatePagerAdapter(fragmentManager) {

    override fun getItem(position: Int): Fragment {
        return questionsArray[position] as Fragment
    }

    override fun getCount(): Int {
        return questionsArray.size
    }
}