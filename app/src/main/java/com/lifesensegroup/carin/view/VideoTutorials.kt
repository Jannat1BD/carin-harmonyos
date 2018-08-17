package com.lifesensegroup.carin.view

import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoTutorialsAdapter
import com.lifesensegroup.carin.model.VideoTutorial
import kotlinx.android.synthetic.main.activity_video_tutorials.*
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.*

class VideoTutorials : AppCompatActivity() {

    private var videoTutorialTutorialsList = emptyList<VideoTutorial>().toMutableList()

    private val supportedTutorialsLanguages = listOf("de", "en", "fr", "ja", "nl", "sv")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_tutorials)

        readVideoTutorialsJson()

        rvVideoTutorials.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        rvVideoTutorials.addItemDecoration(DividerItemDecoration(rvVideoTutorials.context, LinearLayoutManager.VERTICAL))
        rvVideoTutorials.adapter = VideoTutorialsAdapter(this, videoTutorialTutorialsList)

        btnClose.setOnClickListener {
            finish()
        }
    }

    private fun readVideoTutorialsJson(){
        val lang = Locale.getDefault().language
        val videoTutorialFileName = if (supportedTutorialsLanguages.contains(lang)){
            "${lang}_video_tutorials.json"
        } else {
            "en_video_tutorials.json"
        }

        val videoTutorialsTextFile = assets.open(videoTutorialFileName).bufferedReader().use {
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
            videoTutorialTutorialsList.add(video)
        }
    }


}
