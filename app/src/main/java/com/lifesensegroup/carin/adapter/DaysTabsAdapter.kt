package com.lifesensegroup.carin.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentStatePagerAdapter
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.Appl
import com.lifesensegroup.carin.view.fragment.MeasuringDayFragment

class DaysTabsAdapter(fragmentManager: FragmentManager, private val fragments: List<MeasuringDayFragment>) : FragmentStatePagerAdapter(fragmentManager) {

    override fun getItem(position: Int): Fragment {
        return fragments[position]
    }

    override fun getCount(): Int {
        return fragments.size
    }

    override fun getPageTitle(position: Int): CharSequence? {
        return String.format(Appl.context().resources.getString(R.string.day), fragments[position].dayNumber)
    }

}