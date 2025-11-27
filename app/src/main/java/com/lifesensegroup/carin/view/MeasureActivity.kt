package com.lifesensegroup.carin.view

import android.os.Bundle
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
import com.lifesensegroup.carin.view.fragment.MeasuringDayFragment
import com.lifesensegroup.carin.util.customized
import java.util.*

class MeasureActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMeasureBinding
    private lateinit var viewPagerAdapter: DaysTabsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DBManager.initialize()

        binding = ActivityMeasureBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnClose.setOnClickListener { finish() }

        binding.fab.setOnClickListener { startMeasuringProcess() }

        setContent()
    }

    override fun onResume() {
        super.onResume()
        setContent()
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
                        quantity = (drink.quantity ?: 0L).toInt(), // ✅ Safe conversion from Long? to Int
                        date = drink.date
                    )
                }.toMutableList()
            }

            MeasuringDayFragment(cycle.number?.toInt() ?: 0, measuringDayChart) // ✅ Safe conversion Long? -> Int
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
                    number = newCycleNumber.toLong(), // ✅ convert Int to Long for DBManager/Cycle
                    startDate = Date(),
                    isFinished = false
                )

                CycleManager.instance.addCycle(newCycle)
                DBManager.instance.addCycle(newCycle)

                SettingsManager.instance.set(Setting.BooleanType.HasEverMeasured, true)
                SettingsManager.instance.set(Setting.IntType.LastCycleNumber, newCycleNumber)

                setContent()
            }
            .setNegativeButton(R.string.cancel) { dialog, _ ->
                dialog.dismiss()
                binding.fab.visibility = View.VISIBLE
            }
            .show()

        dialog.customized()
    }
}
