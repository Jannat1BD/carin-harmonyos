package com.lifesensegroup.carin.view

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoExercisesAdapter
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.enumeration.VideosGettingOption
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.manager.TrainingManager
import com.lifesensegroup.carin.model.ButtonEntity
import com.lifesensegroup.carin.model.ListEntity
import com.lifesensegroup.carin.model.VideoExercise
import com.lifesensegroup.carin.util.Utils
import kotlinx.android.synthetic.main.activity_exercises.*
import org.jetbrains.anko.doAsync
import org.jetbrains.anko.uiThread


class ExercisesActivity : AppCompatActivity() {

    private var videos = listOf<VideoExercise>()

    private var wv1: WebView? = null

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

        wv1 = findViewById<View>(R.id.webView) as WebView
        wv1!!.setWebViewClient(MyBrowser())

            val url = "https://www.javatutorial.net/"
            wv1!!.getSettings().loadsImagesAutomatically = true
            wv1!!.getSettings().javaScriptEnabled = true
            wv1!!.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY)
            wv1!!.loadUrl(url)

    }

    private class MyBrowser : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
            view.loadUrl(url)
            return true
        }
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
            videos = TrainingManager.getVideoExercises(VideosGettingOption.Current)
            uiThread {
                showLoading(false)
                didFinish()
            }
        }
    }

    private fun showLoading(show: Boolean) {
        progressCircle.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun populateVideosLists(){
        showLoading(true)
        doAsync {
            val entitiesList = createEntitiesListFrom(videos)
            uiThread {
                showLoading(false)
                rvVideos.layoutManager = LinearLayoutManager(this@ExercisesActivity, RecyclerView.VERTICAL, false)
                rvVideos.adapter = VideoExercisesAdapter(this@ExercisesActivity, entitiesList)
            }
        }
    }

    private fun createEntitiesListFrom(videosList: List<VideoExercise>) : List<ListEntity> {
        val list = mutableListOf<ListEntity>()
        list.addAll(videosList)
        if (TrainingManager.getTrainingWeek() > 1) list.add(ButtonEntity())
        return list
    }
}

