package com.lifesensegroup.carin.view

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoExercisesAdapter
import com.lifesensegroup.carin.enumeration.Broadcast
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.TrainingManager
import com.lifesensegroup.carin.manager.SensorManager
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.model.VideoExercise
import com.lifesensegroup.carin.model.ButtonEntity
import com.lifesensegroup.carin.model.ListEntity
import com.lifesensegroup.carin.util.Utils
import kotlinx.android.synthetic.main.activity_exercises.*
import org.jetbrains.anko.doAsync
import org.jetbrains.anko.uiThread

class ExercisesActivity : AppCompatActivity() {

    private lateinit var broadcastReceiver: BroadcastReceiver
    private lateinit var intentFilter: IntentFilter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_exercises)

        setWeekTitle()
        btnClose.setOnClickListener {finish()}
        calculateExercises {
            populateVideosLists()
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= 23) {
            Utils.askForWriteExternalStoragePermission(this)
        }
    }

    override fun onResume() {
        super.onResume()
        setConnectionStatusBroadcastReceiver()
        checkSensorConnectivity()
    }

    override fun onPause() {
        super.onPause()
        LocalBroadcastManager.getInstance(this).unregisterReceiver(broadcastReceiver)
    }

    private fun setWeekTitle() {
        if (SettingsManager.instance.get(Setting.StringType.SensorName).isBlank()) {
            //tvWeekTitle.height = 0
            tvWeekTitle.visibility = View.GONE
        } else {
            tvWeekTitle.text = getString(R.string.week, TrainingManager.getTrainingWeek())
        }
    }

    private fun calculateExercises(didFinish: () -> Unit){
        showLoading(true)
        doAsync {
            TrainingManager.calculateVideosIfNecessary()
            uiThread {
                showLoading(false)
                didFinish()
            }
        }
    }

    private fun showLoading(show: Boolean) {
        progressCircle.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun setConnectionStatusBroadcastReceiver() {
        broadcastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                checkSensorConnectivity()
            }
        }
        intentFilter = IntentFilter()
        intentFilter.addAction(Broadcast.CONNECTION_STATUS_CHANGED.name)
        LocalBroadcastManager.getInstance(this).registerReceiver(broadcastReceiver, intentFilter)
    }

    private fun checkSensorConnectivity() {
        imgConnected.visibility = if (SensorManager.getInstance().isConnected) View.VISIBLE else View.INVISIBLE
    }

    private fun populateVideosLists(){
        showLoading(true)
        doAsync {
            val entitiesList = createEntitiesList(TrainingManager.getVideoExercises(true))
            uiThread {
                showLoading(false)
                rvVideos.layoutManager = LinearLayoutManager(this@ExercisesActivity, RecyclerView.VERTICAL, false)
                rvVideos.adapter = VideoExercisesAdapter(this@ExercisesActivity, entitiesList)
            }
        }
    }

    private fun createEntitiesList(videosList: List<VideoExercise>) : List<ListEntity> {
        val list = mutableListOf<ListEntity>()
        list.addAll(videosList)
        if (TrainingManager.getTrainingWeek() > 1) list.add(ButtonEntity())
        return list
    }
}

