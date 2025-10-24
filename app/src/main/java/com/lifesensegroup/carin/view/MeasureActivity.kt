package com.lifesensegroup.carin.view

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.DaysTabsAdapter
import com.lifesensegroup.carin.manager.CycleManager
import com.lifesensegroup.carin.databinding.ActivityMeasureBinding
import com.lifesensegroup.carin.model.DrinkChartComponent
import com.lifesensegroup.carin.model.MeasuringDayChart
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.enumeration.DrinkType
import com.lifesensegroup.carin.view.fragment.MeasuringDayFragment
import com.lifesensegroup.carin.model.Cycle
import java.util.*

class MeasureActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMeasureBinding
    private lateinit var viewPagerAdapter: DaysTabsAdapter
   // val cycle = DBManager.instance.getLastCycle()
    //val drinks = cycle?.let { DBManager.instance.getDrinksForCycle(it) } ?: emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        DBManager.initialize() // <-- ensure initialized

        binding = ActivityMeasureBinding.inflate(layoutInflater)
        setContentView(binding.root)
// Close button
        binding.btnClose.setOnClickListener {finish() }
        val cycle = DBManager.instance.getLastCycle()
        val drinks = cycle?.let { DBManager.instance.getDrinksForCycle(it) } ?: emptyList()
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
        val cycles = DBManager.instance.getCycles()
        if (cycles.isNotEmpty()) {
            setData(cycles)
        } else {
            setNoDataScreen()
        }
    }

    private fun setData(cycles: List<Cycle>) {
        binding.linLayoutNoData.visibility = View.GONE
        binding.daysViewPager.visibility = View.VISIBLE
        setTabs(cycles)
    }

    private fun setTabs(cycles: List<Cycle>) {
        val fragments = cycles.map { cycle ->
            val drinksChart = DBManager.instance.getDrinksForCycle(cycle).map { drink ->
                DrinkChartComponent(
                    drinkType = DrinkType.valueOf(drink.type!!),
                    quantity = drink.quantity ?: 0,
                    date = drink.date ?: Date()
                )
            }.toMutableList()

            val measuringDayChart = MeasuringDayChart().apply {
                startDate = cycle.startDate ?: Date()
                drinks = drinksChart
                numberOfLeaks = 0 // You can also calculate leaks if needed
            }

            MeasuringDayFragment(cycle.number ?: 0, measuringDayChart)
        }

        viewPagerAdapter = DaysTabsAdapter(supportFragmentManager, fragments)
        binding.daysTabLayout.setupWithViewPager(binding.daysViewPager)
        binding.daysViewPager.adapter = viewPagerAdapter

        binding.daysTabLayout.post {
            binding.daysTabLayout.getTabAt(fragments.size - 1)?.select()
            binding.daysViewPager.currentItem = binding.daysTabLayout.selectedTabPosition
        }
    }

    private fun setNoDataScreen() {
        binding.daysViewPager.visibility = View.GONE
        binding.linLayoutNoData.visibility = View.VISIBLE
    }

    private fun buildFragments(): List<MeasuringDayFragment> {
        val cycles = DBManager.instance.getCycles()
        return cycles.map { cycle ->
            val dayChart = MeasuringDayChart().apply {
                startDate = cycle.startDate ?: Date()
                drinks = cycle.getDrinks().map { drink ->
                    DrinkChartComponent(
                        DrinkType.valueOf(drink.type ?: "Water"),
                        drink.quantity ?: 0,
                        drink.date ?: Date()
                    )
                }.toMutableList()
                numberOfLeaks = DBManager.instance.getLeaksForCycle(cycle).size
            }
            MeasuringDayFragment(cycle.number ?: 0, dayChart)
        }
    }


    private fun shouldShowData(): Boolean {
        return true
    }
}
