package com.lifesensegroup.carin.view

import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import com.lifesensegroup.carin.R
import kotlinx.android.synthetic.main.activity_about.*
import org.json.JSONArray

class VideoTutorials : AppCompatActivity() {

    private var videosJsonArray: JSONArray? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_tutorials)

        readVideoTutorialsJson()

        btnClose.setOnClickListener {
            finish()
        }
    }

    private fun readVideoTutorialsJson(){
        val videoTutorialsTextFile = assets.open("video_tutorials.json").bufferedReader().use {
            it.readText()
        }

        Log.d("Json", videoTutorialsTextFile)
    }



}
