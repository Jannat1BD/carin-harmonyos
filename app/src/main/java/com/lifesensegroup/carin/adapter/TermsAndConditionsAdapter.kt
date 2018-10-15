package com.lifesensegroup.carin.adapter

import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentPagerAdapter

class TermsAndConditionsAdapter(fragmentManager: FragmentManager, private val fragmentsArray: ArrayList<Fragment>, private val tabTitles: ArrayList<String>) : FragmentPagerAdapter(fragmentManager) {

    override fun getItem(position: Int): Fragment {
        return fragmentsArray[position]
    }

    override fun getCount(): Int {
        return fragmentsArray.count()
    }

    override fun getPageTitle(position: Int): CharSequence? {
        return tabTitles[position]
    }
}