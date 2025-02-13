package com.lifesensegroup.carin.view

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.DaysTabsAdapter
import com.lifesensegroup.carin.model.MeasuringDayChart
import com.lifesensegroup.carin.model.DrinkChartComponent
import com.lifesensegroup.carin.enumeration.DrinkType
import com.lifesensegroup.carin.view.fragment.MeasuringDayFragment
import kotlinx.android.synthetic.main.activity_measure.*
import java.util.*

class MeasureActivity : AppCompatActivity() {

    private lateinit var viewPagerAdapter: DaysTabsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_measure)
    }

    override fun onResume() {
        super.onResume()
        setContent()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            setContent()
        }
    }

    private fun setContent() {
        if (shouldShowData()) {
            setData()
        } else {
            setNoDataScreen()
        }
    }

    private fun setData() {
        linLayoutNoData.visibility = View.GONE
        daysViewPager.visibility = View.VISIBLE
        setTabs()
    }

    private fun setTabs() {
        val fragments = buildFragments()

        viewPagerAdapter = DaysTabsAdapter(supportFragmentManager, fragments)
        daysTabLayout.setupWithViewPager(daysViewPager)
        daysViewPager.adapter = viewPagerAdapter

        daysTabLayout.postOnAnimation {
            daysTabLayout.getTabAt(fragments.size - 1)?.select()
            daysViewPager.currentItem = daysTabLayout.selectedTabPosition
        }
    }

    private fun setNoDataScreen() {
        daysViewPager.visibility = View.GONE
        linLayoutNoData.visibility = View.VISIBLE
    }

    private fun buildFragments(): List<MeasuringDayFragment> {
        // Create dummy data or fetch real data here
        val measuringDay1 = MeasuringDayChart().apply {
            startDate = Date()  // Set the startDate after creation
            drinks = mutableListOf(
                DrinkChartComponent(DrinkType.Water, 300, Date()),
                DrinkChartComponent(DrinkType.Coffee, 200, Date())
            )
            numberOfLeaks = 1  // ✅ Use numberOfLeaks instead of leaks
        }

        val measuringDay2 = MeasuringDayChart().apply {
            startDate = Date()  // Set the startDate after creation
            drinks = mutableListOf(
                DrinkChartComponent(DrinkType.Tea, 100, Date()),
                DrinkChartComponent(DrinkType.Carbonated, 150, Date())
            )
            numberOfLeaks = 2  // ✅ Use numberOfLeaks instead of leaks
        }

        // Return a list of fragments with valid MeasuringDay objects
        return listOf(
            MeasuringDayFragment(1, measuringDay1),
            MeasuringDayFragment(2, measuringDay2)
        )
    }

    private fun shouldShowData(): Boolean {
        return true // Or some condition based on your app's needs
    }
}
