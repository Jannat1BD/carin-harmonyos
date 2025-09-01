package com.lifesensegroup.carin.view

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoTutorialsAdapter
import com.lifesensegroup.carin.model.VideoTutorial
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.databinding.ActivityVideoTutorialsBinding
import org.json.JSONArray
import org.json.JSONException

class VideoTutorials : AppCompatActivity() {

    private lateinit var binding: ActivityVideoTutorialsBinding
    private val videoTutorialsList = mutableListOf<VideoTutorial>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVideoTutorialsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        readVideoTutorialsJson()

        // Setup RecyclerView
        binding.rvVideoTutorials.layoutManager = LinearLayoutManager(this)
        binding.rvVideoTutorials.adapter = VideoTutorialsAdapter(this, videoTutorialsList)

        // Close button
        binding.btnClose.setOnClickListener { finish() }

        // Request permission if needed
        if (Build.VERSION.SDK_INT >= 23 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
        ) {
            Utils.askForWriteExternalStoragePermission(this)
        }
    }

    private fun readVideoTutorialsJson() {
        val jsonText = assets.open(getString(R.string.video_tutorials_json_uri))
            .bufferedReader()
            .use { it.readText() }

        val jsonArray = try {
            JSONArray(jsonText)
        } catch (e: JSONException) {
            e.printStackTrace()
            return
        }

        for (i in 0 until jsonArray.length()) {
            val videoJson = jsonArray.getJSONObject(i)

            // Determine correct link key
            var linkKey = "link"
            if (!videoJson.has(linkKey)) {
                linkKey += "_V2_1"
                if (!videoJson.has(linkKey)) {
                    linkKey += "_android"
                }
            }

            // Create VideoTutorial object with correct parameters
            val video = VideoTutorial(
                number = i + 1, // ✅ matches your model class
                title = videoJson.getString("title"),
                link = videoJson.getString(linkKey)
            )

            videoTutorialsList.add(video)
        }
    }
}
