package com.lifesensegroup.carin.view

import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoTutorialsAdapter
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.model.VideoTutorial
import com.lifesensegroup.carin.util.Utils
import kotlinx.android.synthetic.main.activity_video_tutorials.*
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.*

class VideoTutorials : AppCompatActivity() {

    private var videoTutorialsList = emptyList<VideoTutorial>().toMutableList()

    private val supportedTutorialsLanguages = listOf("en", "ja", "nl")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_tutorials)

        readVideoTutorialsJson()

        rvVideoTutorials.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        rvVideoTutorials.addItemDecoration(DividerItemDecoration(rvVideoTutorials.context, LinearLayoutManager.VERTICAL))
        rvVideoTutorials.adapter = VideoTutorialsAdapter(this, videoTutorialsList)

        btnClose.setOnClickListener {
            finish()
        }
    }

    private fun readVideoTutorialsJson(){
        val videoTutorialsTextFile = assets.open(SettingsManager.instance.get(Setting.StringType.TutorialsJsonUri)).bufferedReader().use {
            it.readText()
        }

        val jsonArray = try {
            JSONArray(videoTutorialsTextFile)
        } catch (e: JSONException){
            e.printStackTrace()
            return
        }

        for (i in 0..(jsonArray.length()-1)){
            val videoJson = jsonArray[i] as JSONObject

            val linkString = if (videoJson.has("link")){
                videoJson.getString("link")
            } else {
                videoJson.getString("link_android")
            }
            val video = VideoTutorial(videoJson.getString("title"), linkString)

            videoTutorialsList.add(video)
        }
    }
}
