package com.lifesensegroup.carin.view

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.DaysTabsAdapter
import com.lifesensegroup.carin.databinding.ActivityMeasureBinding
import com.lifesensegroup.carin.model.DrinkChartComponent
import com.lifesensegroup.carin.model.MeasuringDayChart
import com.lifesensegroup.carin.enumeration.DrinkType
import com.lifesensegroup.carin.view.fragment.MeasuringDayFragment
import java.util.*

class MeasureActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMeasureBinding
    private lateinit var viewPagerAdapter: DaysTabsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMeasureBinding.inflate(layoutInflater)
        setContentView(binding.root)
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
        binding.linLayoutNoData.visibility = View.GONE
        binding.daysViewPager.visibility = View.VISIBLE
        setTabs()
    }

    private fun setTabs() {
        val fragments = buildFragments()

        viewPagerAdapter = DaysTabsAdapter(supportFragmentManager, fragments)
        binding.daysTabLayout.setupWithViewPager(binding.daysViewPager)
        binding.daysViewPager.adapter = viewPagerAdapter

        binding.daysTabLayout.postOnAnimation {
            binding.daysTabLayout.getTabAt(fragments.size - 1)?.select()
            binding.daysViewPager.currentItem = binding.daysTabLayout.selectedTabPosition
        }
    }

    private fun setNoDataScreen() {
        binding.daysViewPager.visibility = View.GONE
        binding.linLayoutNoData.visibility = View.VISIBLE
    }

    private fun buildFragments(): List<MeasuringDayFragment> {
        val measuringDay1 = MeasuringDayChart().apply {
            startDate = Date()
            drinks = mutableListOf(
                DrinkChartComponent(DrinkType.Water, 300, Date()),
                DrinkChartComponent(DrinkType.Coffee, 200, Date())
            )
            numberOfLeaks = 1
        }

        val measuringDay2 = MeasuringDayChart().apply {
            startDate = Date()
            drinks = mutableListOf(
                DrinkChartComponent(DrinkType.Tea, 100, Date()),
                DrinkChartComponent(DrinkType.Carbonated, 150, Date())
            )
            numberOfLeaks = 2
        }

        return listOf(
            MeasuringDayFragment(1, measuringDay1),
            MeasuringDayFragment(2, measuringDay2)
        )
    }

    private fun shouldShowData(): Boolean {
        return true
    }
}
