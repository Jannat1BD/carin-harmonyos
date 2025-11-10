package com.lifesensegroup.carin.view

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.DaysTabsAdapter
import com.lifesensegroup.carin.databinding.ActivityMeasureBinding
import com.lifesensegroup.carin.enumeration.DrinkType
import com.lifesensegroup.carin.manager.*
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.model.DrinkChartComponent
import com.lifesensegroup.carin.model.MeasuringDayChart
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.view.fragment.MeasuringDayFragment
import java.util.Date
import com.lifesensegroup.carin.enumeration.Setting
import android.content.Intent



class MeasureActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMeasureBinding
    private lateinit var viewPagerAdapter: DaysTabsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DBManager.initialize()

        binding = ActivityMeasureBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnClose.setOnClickListener { finish() }

        // FAB acts as "Start Measuring"
        binding.fab.setOnClickListener {
            startMeasuringProcess()
        }
    }

    override fun onResume() {
        super.onResume()
        setContent()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) setContent()
    }

    private fun setContent() {
        val cycles = DBManager.instance.getCycles(sortAscending = true)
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
        val fragments = buildFragments(cycles)
        viewPagerAdapter = DaysTabsAdapter(supportFragmentManager, fragments)

        binding.daysTabLayout.setupWithViewPager(binding.daysViewPager)
        binding.daysViewPager.adapter = viewPagerAdapter

        binding.daysTabLayout.post {
            if (fragments.isNotEmpty()) {
                binding.daysTabLayout.getTabAt(fragments.size - 1)?.select()
                binding.daysViewPager.currentItem = binding.daysTabLayout.selectedTabPosition
            }
        }
    }

    private fun setNoDataScreen() {
        binding.daysViewPager.visibility = View.GONE
        binding.linLayoutNoData.visibility = View.VISIBLE
    }

    private fun buildFragments(cycles: List<Cycle>): List<MeasuringDayFragment> {
        return cycles.map { cycle ->
            val measuringDayChart = MeasuringDayChart().apply {
                startDate = cycle.startDate
                numberOfLeaks = cycle.getLeaks().size

                drinks = cycle.getDrinks().map { drink ->
                    DrinkChartComponent(
                        drinkType = DrinkType.from(drink.type ?: DrinkType.Water.name),
                        quantity = drink.quantity ?: 0,
                        date = drink.date
                    )
                }.toMutableList()
            }
            MeasuringDayFragment(cycle.number ?: 0, measuringDayChart)
        }
    }

    private fun startMeasuringProcess() {
        binding.fab.visibility = View.GONE

        // 1️⃣ Start syncing with sensor
        SensorManager.getInstance().startSync()

        // 2️⃣ Create a new cycle
        val newCycle = Cycle(
            number = SettingsManager.instance.get(Setting.IntType.LastCycleNumber) + 1,
            startDate = Date(),
            isFinished = false
        )
        CycleManager.instance.addCycle(newCycle)

        // 3️⃣ Save that measuring has started
        SettingsManager.instance.set(Setting.BooleanType.HasEverMeasured, true)

        // 4️⃣ Optional: show dialog before redirecting
        Utils.showStartMeasuringDialog(this@MeasureActivity)

        // 5️⃣ Go to Home screen
        val intent = Intent(this, Home::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
        finish() // close MeasureActivity
    }

}
