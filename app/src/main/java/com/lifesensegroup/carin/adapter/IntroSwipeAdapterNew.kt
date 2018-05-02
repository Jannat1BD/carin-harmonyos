package com.lifesensegroup.carin.adapter

import android.content.Context
import android.support.v4.app.Fragment
import android.support.v4.app.FragmentManager
import android.support.v4.app.FragmentPagerAdapter

import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.view.fragment.FragmentIntroPage

class IntroSwipeAdapterNew(fm: FragmentManager, private val context: Context) : FragmentPagerAdapter(fm) {

    override fun getItem(position: Int): Fragment {
        val text = context.resources.getStringArray(R.array.intro_titles)[position]
        val fragmentIntroPage = FragmentIntroPage()
        fragmentIntroPage.setTitle(text)
        return fragmentIntroPage
    }

    override fun getCount(): Int {
        return context.resources.getStringArray(R.array.intro_titles).size
    }
}
