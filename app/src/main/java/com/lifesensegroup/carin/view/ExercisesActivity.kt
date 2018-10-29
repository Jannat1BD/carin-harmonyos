package com.lifesensegroup.carin.view

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.support.v4.content.LocalBroadcastManager
import android.support.v7.app.AppCompatActivity
import android.support.v7.widget.LinearLayoutManager
import android.view.View
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoExercisesAdapter
import com.lifesensegroup.carin.enumeration.Broadcast
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.PersonalizedTrainingManager
import com.lifesensegroup.carin.manager.SensorManager
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.model.VideoExercise
import com.lifesensegroup.carin.util.ButtonEntity
import com.lifesensegroup.carin.util.ListEntity
import kotlinx.android.synthetic.main.activity_exercises.*
import org.jetbrains.anko.doAsync
import org.jetbrains.anko.uiThread

class ExercisesActivity : AppCompatActivity() {

    private lateinit var broadcastReceiver: BroadcastReceiver
    private lateinit var intentFilter: IntentFilter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_exercises)

        tvLevelTitle.text = getString(R.string.level, PersonalizedTrainingManager.getTrainingLevel() )
        btnClose.setOnClickListener {finish()}
        calculateExercises {
            populateVideosLists()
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

    private fun calculateExercises(didFinish: () -> Unit){
        showLoading(true)
        doAsync {
            PersonalizedTrainingManager.calculateVideosIfNecessary()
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
        doAsync {
            val videosList = mutableListOf<VideoExercise>()
            videosList.addAll(PersonalizedTrainingManager.getStandardVideoExercises(true))
            videosList.addAll(PersonalizedTrainingManager.getPersonalizedVideoExercises(true))
            uiThread {
                rvVideos.layoutManager = LinearLayoutManager(this@ExercisesActivity, LinearLayoutManager.VERTICAL, false)
                rvVideos.adapter = VideoExercisesAdapter(this@ExercisesActivity, createEntitiesList(videosList))
            }
        }
    }

    private fun createEntitiesList(videosList: List<VideoExercise>) : List<ListEntity> {
        val list = mutableListOf<ListEntity>()
        list.addAll(videosList)
        if (PersonalizedTrainingManager.getTrainingLevel() > 1) list.add(ButtonEntity())
        return list
    }
}

