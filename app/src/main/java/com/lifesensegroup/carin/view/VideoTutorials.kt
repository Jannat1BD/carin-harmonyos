package com.lifesensegroup.carin.view

import android.os.AsyncTask
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.util.Log
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoTutorialsAdapter
import com.lifesensegroup.carin.model.VideoTutorial
import kotlinx.android.synthetic.main.activity_video_tutorials.*
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class VideoTutorials : AppCompatActivity() {

    private var videoTutorialTutorialsList = emptyList<VideoTutorial>().toMutableList()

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
        val videoTutorialsTextFile = assets.open("video_tutorials_android.json").bufferedReader().use {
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
            val video = VideoTutorial(videoJson.getString("title"), videoJson.getString("link"))
            videoTutorialTutorialsList.add(video)
        }
    }


}
