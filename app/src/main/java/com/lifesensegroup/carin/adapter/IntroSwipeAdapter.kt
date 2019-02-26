package com.lifesensegroup.carin.adapter

import android.content.Context
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter

import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.view.fragment.FragmentIntroPage

class IntroSwipeAdapter(fm: FragmentManager, private val context: Context) : FragmentPagerAdapter(fm) {

    override fun getItem(position: Int): Fragment {
        val text = context.resources.getStringArray(R.array.intro_titles)[position]
        val fragmentIntroPage = FragmentIntroPage()
        fragmentIntroPage.title = text
        return fragmentIntroPage
    }

    override fun getCount(): Int {
        return context.resources.getStringArray(R.array.intro_titles).size
    }
}
