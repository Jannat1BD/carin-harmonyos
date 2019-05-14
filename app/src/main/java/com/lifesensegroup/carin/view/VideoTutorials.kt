package com.lifesensegroup.carin.view

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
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

class VideoTutorials : AppCompatActivity() {

    private var videoTutorialsList = emptyList<VideoTutorial>().toMutableList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_tutorials)

        readVideoTutorialsJson()

        rvVideoTutorials.layoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)
        rvVideoTutorials.addItemDecoration(DividerItemDecoration(rvVideoTutorials.context, LinearLayoutManager.VERTICAL))
        rvVideoTutorials.adapter = VideoTutorialsAdapter(this, videoTutorialsList)

        btnClose.setOnClickListener { finish() }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= 23) {
            Utils.askForWriteExternalStoragePermission(this)
        }
    }

    private fun readVideoTutorialsJson(){
        val videoTutorialsTextFile = assets.open(resources.getString(R.string.video_tutorials_json_uri)).bufferedReader().use {
            it.readText()
        }

        val jsonArray = try {
            JSONArray(videoTutorialsTextFile)
        } catch (e: JSONException){
            e.printStackTrace()
            return
        }

        for (i in 0 until jsonArray.length()){
            val videoJson = jsonArray[i] as JSONObject

            var linkKey = "link"
            if (!videoJson.has(linkKey)){
                linkKey += "_" + ProfileManager.instance.get(ProfileInfo.StringType.SensorType)
                if (!videoJson.has(linkKey)){
                    linkKey += "_android"
                }
            }

            val video = VideoTutorial(i+1, videoJson.getString("title"), videoJson.getString(linkKey))

            videoTutorialsList.add(video)
        }
    }
}
