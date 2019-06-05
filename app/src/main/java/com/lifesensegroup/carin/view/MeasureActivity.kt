package com.lifesensegroup.carin.view

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentTransaction
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.DaysTabsAdapter
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.view.fragment.MeasuringDayFragment
import com.vicpin.krealmextensions.querySorted
import io.realm.Sort
import kotlinx.android.synthetic.main.activity_measure.*
import org.jetbrains.anko.sdk25.coroutines.onClick

class MeasureActivity : AppCompatActivity() {

    private lateinit var viewPagerAdapter: DaysTabsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_measure)

        btnClose.onClick { finish() }

        if (DBManager.instance.getCycles(Sort.ASCENDING).isNotEmpty()) {
            setTabs()
        } else {
            setNoDataScreen()
        }
    }

    private fun setTabs() {
        val fragments = buildFragments()

        viewPagerAdapter = DaysTabsAdapter(supportFragmentManager, fragments)
        daysTabLayout.setupWithViewPager(daysViewPager)
        daysViewPager.adapter = viewPagerAdapter

        daysTabLayout.postOnAnimation {
            daysTabLayout.getTabAt(fragments.size-1)?.select()
            daysViewPager.currentItem = daysTabLayout.selectedTabPosition
        }
    }

    private fun setNoDataScreen() {
        daysViewPager.visibility = View.GONE
    }

    private fun buildFragments() : List<MeasuringDayFragment> {
        val fragments = mutableListOf<MeasuringDayFragment>()
        for (cycle in Cycle().querySorted("number", Sort.ASCENDING)) {
            cycle.number?.let { number ->
                fragments.add(MeasuringDayFragment(number))
            }
        }
        return fragments
    }
}