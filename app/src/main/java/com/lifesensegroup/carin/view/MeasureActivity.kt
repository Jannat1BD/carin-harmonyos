package com.lifesensegroup.carin.view

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.DaysTabsAdapter
import com.lifesensegroup.carin.databinding.ActivityMeasureBinding
import com.lifesensegroup.carin.enumeration.DrinkType
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.manager.CycleManager
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.model.DrinkChartComponent
import com.lifesensegroup.carin.model.MeasuringDayChart
import com.lifesensegroup.carin.view.fragment.MeasuringDayFragment
import com.lifesensegroup.carin.util.Utils
import java.util.*
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.SensorManager
import com.lifesensegroup.carin.manager.SettingsManager
import androidx.appcompat.app.AlertDialog
import com.lifesensegroup.carin.util.customized


class MeasureActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMeasureBinding
    private lateinit var viewPagerAdapter: DaysTabsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DBManager.initialize()

        binding = ActivityMeasureBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnClose.setOnClickListener { finish() }

        // FAB acts as "Start Measuring" – optional
        binding.fab.setOnClickListener { startMeasuringProcess() }

        // Show current cycles if any
        setContent()
    }

    override fun onResume() {
        super.onResume()
        setContent() // Refresh every time user opens Measure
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
                binding.daysTabLayout.getTabAt(0)?.select()
                binding.daysViewPager.currentItem = 0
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
                numberOfLeaks = DBManager.instance.getLeaksForCycle(cycle).size
                drinks = DBManager.instance.getDrinksForCycle(cycle).map { drink ->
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


    /*  17 Nov 2025
    private fun startMeasuringProcess() {
        binding.fab.visibility = View.GONE

        // Start syncing with sensor
        SensorManager.getInstance().startSync()

        // Create a new cycle
        val newCycleNumber = SettingsManager.instance.get(Setting.IntType.LastCycleNumber) + 1
        val newCycle = Cycle(
            number = newCycleNumber,
            startDate = Date(),
            isFinished = false
        )

        // Add to both managers
        CycleManager.instance.addCycle(newCycle)
        DBManager.instance.addCycle(newCycle)

        // Update SettingsManager
        SettingsManager.instance.set(Setting.BooleanType.HasEverMeasured, true)
        SettingsManager.instance.set(Setting.IntType.LastCycleNumber, newCycleNumber)

        // Show start measuring dialog
        Utils.showStartMeasuringDialog(this)

        // Refresh Measure screen to show Day 1 / Leak 0
        setContent()

        // Re-enable FAB after delay
        binding.fab.postDelayed({ binding.fab.visibility = View.VISIBLE }, 2000)
    }   */ //17 nov 2025

    private fun startMeasuringProcess() {
        binding.fab.visibility = View.GONE

        // Show start measuring dialog
        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.start_measuring)
            .setMessage(R.string.start_measuring_details)
            .setPositiveButton(R.string.start) { _, _ ->
                // Start syncing with sensor only if user clicks Start
                SensorManager.getInstance().startSync()

                // Create a new cycle
                val newCycleNumber = SettingsManager.instance.get(Setting.IntType.LastCycleNumber) + 1
                val newCycle = Cycle(
                    number = newCycleNumber,
                    startDate = Date(),
                    isFinished = false
                )

                // Add to both managers
                CycleManager.instance.addCycle(newCycle)
                DBManager.instance.addCycle(newCycle)

                // Update SettingsManager
                SettingsManager.instance.set(Setting.BooleanType.HasEverMeasured, true)
                SettingsManager.instance.set(Setting.IntType.LastCycleNumber, newCycleNumber)

                // Refresh Measure screen to show Day 1 / Leak 0
                setContent()
            }
            .setNegativeButton(R.string.cancel) { dialog, _ ->
                dialog.dismiss()
                // Restore FAB visibility
                binding.fab.visibility = View.VISIBLE
            }
            .show()

        dialog.customized()
    }

}
