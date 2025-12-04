package com.lifesensegroup.carin.view

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.DaysTabsAdapter
import com.lifesensegroup.carin.databinding.ActivityMeasureBinding
import com.lifesensegroup.carin.enumeration.DrinkType
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.manager.CycleManager
import com.lifesensegroup.carin.manager.SensorManager
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.model.DrinkChartComponent
import com.lifesensegroup.carin.model.MeasuringDayChart
import com.lifesensegroup.carin.util.ObjectBoxManager
import com.lifesensegroup.carin.view.fragment.MeasuringDayFragment
import com.lifesensegroup.carin.util.customized
import java.util.*

class MeasureActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMeasureBinding
    private lateinit var viewPagerAdapter: DaysTabsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ObjectBox FIRST
        ObjectBoxManager.init(this)

        // Initialize DBManager
        DBManager.initialize()

        // Initialize CycleManager
        CycleManager.instance.initialize()

        binding = ActivityMeasureBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Debug: Check what's in ObjectBox
        debugObjectBoxContents()

        binding.btnClose.setOnClickListener { finish() }

        binding.fab.setOnClickListener { startMeasuringProcess() }

        // Check if already measuring when activity starts
        if (CycleManager.instance.isMeasuring()) {
            binding.fab.visibility = View.GONE
        }

        setContent()
    }

    private fun debugObjectBoxContents() {
        Log.d("MeasureActivity", "=== DEBUG ObjectBox Contents ===")

        // Check all cycles
        val allCycles = ObjectBoxManager.getAllCycles()
        Log.d("MeasureActivity", "Total cycles in ObjectBox: ${allCycles.size}")

        allCycles.forEach { cycle ->
            Log.d("MeasureActivity", "Cycle ${cycle.number}: Start=${cycle.startDate}, Finished=${cycle.isFinished}")

            // Check drinks for this cycle
            val drinks = ObjectBoxManager.getDrinksForCycle(cycle.number ?: 0L)
            Log.d("MeasureActivity", "  - Drinks in cycle ${cycle.number}: ${drinks.size}")

            drinks.forEachIndexed { index, drink ->
                Log.d("MeasureActivity", "    ${index + 1}. ${drink.type}: ${drink.quantity} ml at ${drink.date}")
            }
        }
        Log.d("MeasureActivity", "=== END DEBUG ===")
    }

    override fun onResume() {
        super.onResume()
        // Check again in case measurement started from Home activity
        if (CycleManager.instance.isMeasuring()) {
            binding.fab.visibility = View.GONE
        }
        setContent()
    }

    private fun setContent() {
        // Try to get cycles from ObjectBox first
        val cyclesFromObjectBox = ObjectBoxManager.getAllCycles()

        val cycles = if (cyclesFromObjectBox.isNotEmpty()) {
            Log.d("MeasureActivity", "Using ${cyclesFromObjectBox.size} cycles from ObjectBox")
            cyclesFromObjectBox
        } else {
            // Fallback to DBManager
            val dbCycles = DBManager.instance.getCycles(sortAscending = true)
            Log.d("MeasureActivity", "Using ${dbCycles.size} cycles from DBManager (fallback)")
            dbCycles
        }

        if (cycles.isNotEmpty()) {
            setData(cycles)
        } else {
            setNoDataScreen()
        }

        // Hide FAB if currently measuring
        if (CycleManager.instance.isMeasuring()) {
            binding.fab.visibility = View.GONE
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
            // Get cycle number
            val cycleNumber = cycle.number ?: 0L

            // Get drinks from ObjectBox for this cycle
            val drinksFromObjectBox = ObjectBoxManager.getDrinksForCycle(cycleNumber)

            Log.d("MeasureActivity", "Building fragment for cycle $cycleNumber: ${drinksFromObjectBox.size} drinks from ObjectBox")

            val measuringDayChart = MeasuringDayChart().apply {
                startDate = cycle.startDate

                // Convert drinks to DrinkChartComponent
                drinks = drinksFromObjectBox.map { drink ->
                    DrinkChartComponent(
                        drinkType = DrinkType.from(drink.type ?: DrinkType.Water.name),
                        quantity = (drink.quantity ?: 0L).toInt(),
                        date = drink.date
                    )
                }.toMutableList()

                // Get leaks if needed
                numberOfLeaks = DBManager.instance.getLeaksForCycle(cycle).size
            }

            MeasuringDayFragment(cycle.number?.toInt() ?: 0, measuringDayChart)
        }
    }

    private fun startMeasuringProcess() {
        binding.fab.visibility = View.GONE

        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.start_measuring)
            .setMessage(R.string.start_measuring_details)
            .setPositiveButton(R.string.start) { _, _ ->
                SensorManager.getInstance().startSync()

                val newCycleNumber = SettingsManager.instance.get(Setting.IntType.LastCycleNumber) + 1
                val newCycle = Cycle(
                    number = newCycleNumber.toLong(),
                    startDate = Date(),
                    endDate = Date(Date().time + 24 * 60 * 60 * 1000), // Add endDate
                    isFinished = false
                )

                // Save to both ObjectBox and DBManager
                CycleManager.instance.addCycle(newCycle)
                DBManager.instance.addCycle(newCycle)
                ObjectBoxManager.addCycle(newCycle)

                SettingsManager.instance.set(Setting.BooleanType.HasEverMeasured, true)
                SettingsManager.instance.set(Setting.IntType.LastCycleNumber, newCycleNumber)

                // FAB should stay hidden
                binding.fab.visibility = View.GONE

                setContent()
            }
            .setNegativeButton(R.string.cancel) { dialog, _ ->
                dialog.dismiss()
                // Only show FAB if not currently measuring
                if (!CycleManager.instance.isMeasuring()) {
                    binding.fab.visibility = View.VISIBLE
                }
            }
            .show()

        dialog.customized()
    }
}