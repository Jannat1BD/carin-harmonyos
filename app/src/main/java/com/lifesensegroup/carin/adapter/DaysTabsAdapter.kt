package com.lifesensegroup.carin.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentStatePagerAdapter
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.Appl
import com.lifesensegroup.carin.view.fragment.MeasuringDayFragment

class DaysTabsAdapter(
    fragmentManager: FragmentManager,
    var fragments: List<MeasuringDayFragment>
) : FragmentStatePagerAdapter(fragmentManager, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {

    override fun getItem(position: Int): Fragment {
        return fragments[position]
    }

    override fun getCount(): Int {
        return fragments.size
    }

    override fun getPageTitle(position: Int): CharSequence? {
        return String.format(Appl.context().resources.getString(R.string.day), fragments[position].dayNumber)
    }

    // Add this function to update fragments dynamically
    fun updateFragments(newFragments: List<MeasuringDayFragment>) {
        fragments = newFragments
        notifyDataSetChanged()
    }

    // Ensure fragment positions are updated properly
    override fun getItemPosition(`object`: Any): Int {
        return POSITION_NONE
    }
}
